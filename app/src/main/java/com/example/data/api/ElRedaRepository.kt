package com.example.data.api

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.CalculatorLead
import com.example.data.model.ChannelPerformance
import com.example.data.model.ChatMessage
import com.example.data.model.ClientReview
import com.example.data.model.DesignStatsItem
import com.example.data.model.GalleryProject
import com.example.data.model.GroqChatRequest
import com.example.data.model.GroqMessageDto
import com.example.data.model.GrowthDashboardData
import com.example.data.model.GrowthSummary
import com.example.data.model.JotunColor
import com.example.data.model.ShareLinkRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import java.io.IOException

class ElRedaRepository(
    private val db: FirebaseFirestore,
    private val groqApiService: GroqApiService = GroqApiService.create(),
    private val supabaseApiService: SupabaseApiService = SupabaseApiService(),
    private val telegramNotifier: TelegramNotifier = TelegramNotifier(),
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun actorUserId(): String = auth.currentUser?.uid ?: GUEST_USER_ID

    fun observeJotunColors(currentUserId: String?): Flow<List<JotunColor>> = flow {
        val path = "jotun_colors"
        val curatedByCode = CuratedCatalog.jotunColors.associateBy { it.code.trim() }
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    val remote = snapshot.documents.mapNotNull { doc ->
                        val parsed = runCatching {
                            doc.toObject(
                                JotunColor::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()

                        val code = (doc.getString("code") ?: parsed?.code).orEmpty().trim()
                        val curated = curatedByCode[code]
                        val remoteImageUrl = (
                            doc.getString("imageUrl")
                                ?: doc.getString("image_url")
                                ?: doc.getString("photoUrl")
                                ?: parsed?.imageUrl
                            ).orEmpty().trim()
                        val nameAr = (
                            doc.getString("nameAr")
                                ?: doc.getString("name_ar")
                                ?: doc.getString("name")
                                ?: doc.getString("title")
                                ?: parsed?.nameAr
                            ).orEmpty().trim().ifBlank { curated?.nameAr.orEmpty() }
                        val nameEn = (
                            doc.getString("nameEn")
                                ?: doc.getString("name_en")
                                ?: parsed?.nameEn
                            ).orEmpty().trim().ifBlank { curated?.nameEn.orEmpty() }
                        val hex = (
                            doc.getString("hex")
                                ?: doc.getString("hexCode")
                                ?: doc.getString("colorHex")
                                ?: parsed?.hex
                            ).orEmpty().trim().ifBlank { curated?.hex ?: "#C87A3E" }
                        val category = (doc.getString("category") ?: parsed?.category)
                            .orEmpty().trim().ifBlank { curated?.category ?: "ألوان مميزة" }
                        val finishType = (doc.getString("finishType") ?: parsed?.finishType)
                            .orEmpty().trim().ifBlank { curated?.finishType ?: "جوتن فينوماستيك" }
                        val description = (doc.getString("description") ?: parsed?.description)
                            .orEmpty().trim().ifBlank { curated?.description.orEmpty() }
                        val theme = (
                            doc.getString("theme")
                                ?: doc.getString("journeyTheme")
                                ?: parsed?.theme
                            ).orEmpty().trim().ifBlank { curated?.theme.orEmpty() }
                        val isPopular = doc.getBoolean("isPopular")
                            ?: doc.getBoolean("popular")
                            ?: parsed?.isPopular
                            ?: curated?.isPopular
                            ?: false

                        if (code.isBlank() && nameAr.isBlank() && nameEn.isBlank()) {
                            null
                        } else {
                            JotunColor(
                                id = doc.id,
                                nameAr = nameAr,
                                nameEn = nameEn,
                                code = code.ifBlank { doc.id },
                                hex = hex,
                                imageUrl = remoteImageUrl,
                                localImageRes = null,
                                category = category,
                                finishType = finishType,
                                description = description,
                                theme = theme,
                                isPopular = isPopular,
                                published = doc.getBoolean("published") ?: true
                            )
                        }
                    }

                    if (remote.isNotEmpty()) {
                        val existingCodes = remote.map { it.code.trim() }.toSet()
                        remote + CuratedCatalog.jotunColors.filterNot { it.code.trim() in existingCodes }
                    } else {
                        CuratedCatalog.jotunColors
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(CuratedCatalog.jotunColors)
                }
        )
    }

    // Syncs remote Firestore `portfolio` + Supabase `portfolio` + all 9 local PORTFOLIO_ITEMS seamlessly
    fun observeGalleryProjects(currentUserId: String?): Flow<List<GalleryProject>> = flow {
        val supabaseItems = supabaseApiService.fetchPortfolioProjects()
        val initialMerged = mergePortfolioLists(supabaseItems, emptyList())
        emit(initialMerged)

        val path = "portfolio"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    val firestoreItems = snapshot.toObjects(
                        GalleryProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    mergePortfolioLists(firestoreItems, supabaseItems)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(initialMerged)
                }
        )
    }

    private fun mergePortfolioLists(
        primaryRemote: List<GalleryProject>,
        secondaryRemote: List<GalleryProject>
    ): List<GalleryProject> {
        val combined = mutableListOf<GalleryProject>()
        val seenIds = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        (primaryRemote + secondaryRemote + CuratedCatalog.PORTFOLIO_ITEMS).forEach { item ->
            val normTitle = item.title.trim()
            if (item.id !in seenIds && normTitle !in seenTitles) {
                seenIds.add(item.id)
                seenTitles.add(normTitle)
                combined.add(item)
            }
        }
        return combined
    }

    fun observeReviews(currentUserId: String?): Flow<List<ClientReview>> = flow {
        val path = "reviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    val remote = snapshot.toObjects(
                        ClientReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    if (remote.isNotEmpty()) {
                        val remoteIds = remote.map { it.id }.toSet()
                        remote + CuratedCatalog.clientReviews.filterNot { it.id in remoteIds }
                    } else {
                        CuratedCatalog.clientReviews
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(CuratedCatalog.clientReviews)
                }
        )
    }

    fun observeUserLeads(userId: String?): Flow<List<CalculatorLead>> = flow {
        if (userId.isNullOrBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "calculator_leads"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CalculatorLead::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Tracks visitor entry in Firestore analytics/visitorStats strictly compliant with monotonic rules (1/1 on create, +1 on update)
    suspend fun recordVisitorStats(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences("elreda_analytics", Context.MODE_PRIVATE)
        val isUnique = !prefs.getBoolean("has_visited_unique", false)
        val docRef = db.collection("analytics").document("visitorStats")

        try {
            val (total, unique) = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    val payload = mapOf(
                        "totalVisits" to 1L,
                        "uniqueVisitors" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(docRef, payload)
                    1L to 1L
                } else {
                    val currentTotal = (snap.get("totalVisits") as? Number)?.toLong() ?: 0L
                    val currentUnique = (snap.get("uniqueVisitors") as? Number)?.toLong() ?: 0L
                    val nextTotal = currentTotal + 1L
                    val nextUnique = if (isUnique) currentUnique + 1L else currentUnique
                    val payload = mapOf(
                        "totalVisits" to nextTotal,
                        "uniqueVisitors" to nextUnique,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.update(docRef, payload)
                    nextTotal to nextUnique
                }
            }.await()

            if (isUnique) {
                prefs.edit().putBoolean("has_visited_unique", true).apply()
            }
            telegramNotifier.notifyNewVisitor(totalVisits = total, uniqueVisitors = unique)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Log.w("ElRedaRepository", "Firestore visitorStats update failed: ${e.message}")
        }
    }

    suspend fun submitCalculatorLead(
        customerName: String,
        phone: String,
        areaSqm: Double,
        finishTier: String,
        workType: String,
        kitchensCount: Int,
        bathroomsCount: Int,
        notes: String?,
        materialsSummary: String,
        attributionSource: String? = null,
        referredDesignId: String? = null
    ): Result<Unit> {
        var docPath = "calculator_leads"
        return try {
            val uid = actorUserId()
            val cleanName = customerName.trim().ifBlank { "عميل حاسبة المواد" }.take(80)
            val cleanPhone = phone.trim()
            val cleanTier = finishTier.trim().ifBlank { "لوكس" }.take(40)
            val cleanWorkType = workType.trim().ifBlank { "دهانات فقط" }.take(60)
            val safeKitchens = kitchensCount.coerceIn(0, 50)
            val safeBathrooms = bathroomsCount.coerceIn(0, 50)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
            val cleanSource = attributionSource?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val cleanDesignId = DeepLinkParser.sanitizeId(referredDesignId)
            val cleanSummary = materialsSummary.trim().take(1500)

            require(cleanName.length in 2..80) { "الاسم يجب أن يكون بين حرفين و80 حرفاً" }
            require(cleanPhone.length in 8..20) { "رقم الهاتف يجب أن يكون بين 8 و20 رقماً" }
            require(areaSqm > 0.0 && areaSqm <= 10000.0) { "المساحة يجب أن تكون بين 1 و10000 متر مربع" }
            require(cleanSummary.isNotEmpty()) { "ملخص المواد مطلوب" }

            val docRef = db.collection("calculator_leads").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("customerName", cleanName)
                put("phone", cleanPhone)
                put("areaSqm", areaSqm)
                put("finishTier", cleanTier)
                put("workType", cleanWorkType)
                put("kitchensCount", safeKitchens)
                put("bathroomsCount", safeBathrooms)
                if (cleanNotes != null) put("notes", cleanNotes)
                if (cleanSource != null) put("attributionSource", cleanSource)
                if (cleanDesignId != null) put("referredDesignId", cleanDesignId)
                put("materialsSummary", cleanSummary)
                put("status", "pending")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.set(payload).await()
            writeOrderTrackingMirror(
                orderId = docRef.id,
                phone = cleanPhone,
                serviceType = cleanWorkType,
                finishTier = cleanTier,
                areaSqm = areaSqm
            )
            recordServiceRequestMetric()
            telegramNotifier.notifyCalculatorLead(
                customerName = cleanName,
                phone = cleanPhone,
                areaSqm = areaSqm,
                materialsSummary = cleanSummary,
                notes = listOfNotNull(
                    "نوع الشغل: $cleanWorkType",
                    "مستوى التشطيب: $cleanTier",
                    "مطابخ: $safeKitchens | حمامات: $safeBathrooms",
                    cleanSource?.let { "المصدر: $it" },
                    cleanNotes
                ).joinToString(" | ")
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(toArabicFirestoreException(e, "تعذر حفظ طلب الحاسبة في قاعدة البيانات."))
        }
    }

    suspend fun submitOrder(
        customerName: String,
        phone: String,
        address: String?,
        serviceType: String?,
        finishTier: String,
        workType: String,
        kitchensCount: Int,
        bathroomsCount: Int,
        areaSqm: Double,
        colorCode: String?,
        preferredDate: String? = null,
        notes: String? = null,
        attributionSource: String? = null,
        referredDesignId: String? = null
    ): Result<Unit> {
        var docPath = "orders"
        return try {
            val uid = actorUserId()
            val cleanName = customerName.trim()
            val cleanPhone = phone.trim()
            val cleanAddress = address?.trim()?.takeIf { it.isNotEmpty() }?.take(150)
            val cleanWorkType = workType.trim().ifBlank { "دهانات فقط" }.take(60)
            val cleanService = serviceType?.trim()?.takeIf { it.isNotEmpty() }?.take(100) ?: cleanWorkType
            val cleanTier = finishTier.trim().ifBlank { "لوكس" }.take(40)
            val safeKitchens = kitchensCount.coerceIn(0, 50)
            val safeBathrooms = bathroomsCount.coerceIn(0, 50)
            val cleanColor = colorCode?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
            val cleanDate = preferredDate?.trim()?.takeIf { it.isNotEmpty() }?.take(60)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
            val cleanSource = attributionSource?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val cleanDesignId = DeepLinkParser.sanitizeId(referredDesignId)

            require(cleanName.length in 2..80) { "الاسم يجب أن يكون بين حرفين و80 حرفاً" }
            require(cleanPhone.length in 8..20) { "رقم التليفون يجب أن يكون بين 8 و20 رقماً" }
            require(areaSqm > 0.0 && areaSqm <= 10000.0) { "المساحة التقريبية يجب أن تكون بين 1 و10000 متر مربع" }

            val docRef = db.collection("orders").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("customerName", cleanName)
                put("phone", cleanPhone)
                if (cleanAddress != null) put("address", cleanAddress)
                put("serviceType", cleanService)
                put("finishTier", cleanTier)
                put("workType", cleanWorkType)
                put("kitchensCount", safeKitchens)
                put("bathroomsCount", safeBathrooms)
                put("areaSqm", areaSqm)
                if (cleanColor != null) put("colorCode", cleanColor)
                if (cleanDate != null) put("preferredDate", cleanDate)
                if (cleanNotes != null) put("notes", cleanNotes)
                if (cleanSource != null) put("attributionSource", cleanSource)
                if (cleanDesignId != null) put("referredDesignId", cleanDesignId)
                put("status", "pending")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.set(payload).await()
            writeOrderTrackingMirror(
                orderId = docRef.id,
                phone = cleanPhone,
                serviceType = "$cleanWorkType ($cleanService)",
                finishTier = cleanTier,
                areaSqm = areaSqm
            )
            recordServiceRequestMetric()
            val combinedNotes = listOfNotNull(
                "نوع الشغل: $cleanWorkType",
                "مستوى التشطيب: $cleanTier",
                "مطابخ: $safeKitchens | حمامات: $safeBathrooms",
                cleanSource?.let { "المصدر: $it" },
                cleanDate?.let { "التاريخ المفضل: $it" },
                cleanNotes
            ).joinToString(" | ").takeIf { it.isNotEmpty() }
            telegramNotifier.notifyOrder(
                customerName = cleanName,
                phone = cleanPhone,
                address = cleanAddress ?: "غير محدد",
                serviceType = "$cleanWorkType - $cleanService",
                areaSqm = areaSqm,
                colorCode = cleanColor.orEmpty(),
                notes = combinedNotes
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(toArabicFirestoreException(e, "تعذر حفظ طلب المعاينة في قاعدة البيانات."))
        }
    }

    private suspend fun writeOrderTrackingMirror(
        orderId: String,
        phone: String,
        serviceType: String,
        finishTier: String,
        areaSqm: Double
    ) {
        val trackingDocId = buildTrackingDocId(phone) ?: return
        val trackingPayload = mapOf(
            "orderId" to orderId,
            "serviceType" to serviceType,
            "finishTier" to finishTier,
            "areaSqm" to areaSqm,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("order_tracking")
                .document(trackingDocId)
                .set(trackingPayload)
                .await()
        }.onFailure { err ->
            Log.w("ElRedaRepository", "order_tracking mirror write failed: ${err.message}")
        }
    }

    suspend fun trackOrdersByPhone(rawPhone: String): Result<List<com.example.data.model.OrderTrackingInfo>> {
        val normalized = normalizePhoneDigits(rawPhone)
        if (normalized.length !in 8..20) {
            return Result.failure(IllegalArgumentException("يرجى إدخال رقم تليفون صحيح (من 8 إلى 20 رقماً)."))
        }
        val trackingDocId = "track_$normalized"
        return try {
            val results = mutableListOf<com.example.data.model.OrderTrackingInfo>()
            val seenOrderIds = mutableSetOf<String>()

            // If signed in, check user's direct orders first for live dashboard updates
            val uid = auth.currentUser?.uid
            if (!uid.isNullOrBlank()) {
                runCatching {
                    val userOrders = db.collection("orders")
                        .whereEqualTo("userId", uid)
                        .get()
                        .await()
                    userOrders.documents.forEach { doc ->
                        val docPhone = normalizePhoneDigits(doc.getString("phone").orEmpty())
                        if (docPhone == normalized) {
                            val info = com.example.data.model.OrderTrackingInfo(
                                id = doc.id,
                                orderId = doc.id,
                                serviceType = doc.getString("serviceType").orEmpty().ifBlank { "طلب معاينة" },
                                finishTier = doc.getString("finishTier").orEmpty().ifBlank { "لوكس" },
                                areaSqm = (doc.get("areaSqm") as? Number)?.toDouble() ?: 0.0,
                                status = doc.getString("status").orEmpty().ifBlank { "pending" },
                                updatedAt = doc.getTimestamp("updatedAt") ?: doc.getTimestamp("createdAt")
                            )
                            seenOrderIds.add(doc.id)
                            results.add(info)
                        }
                    }
                }
            }

            // Read non-PII tracking projection (works for both Guest Mode and Signed-In)
            val trackDoc = db.collection("order_tracking")
                .document(trackingDocId)
                .get()
                .await()
            if (trackDoc.exists()) {
                val oid = trackDoc.getString("orderId").orEmpty().ifBlank { trackDoc.id }
                if (oid !in seenOrderIds) {
                    results.add(
                        com.example.data.model.OrderTrackingInfo(
                            id = trackDoc.id,
                            orderId = oid,
                            serviceType = trackDoc.getString("serviceType").orEmpty().ifBlank { "طلب معاينة" },
                            finishTier = trackDoc.getString("finishTier").orEmpty().ifBlank { "لوكس" },
                            areaSqm = (trackDoc.get("areaSqm") as? Number)?.toDouble() ?: 0.0,
                            status = trackDoc.getString("status").orEmpty().ifBlank { "pending" },
                            updatedAt = trackDoc.getTimestamp("updatedAt") ?: trackDoc.getTimestamp("createdAt")
                        )
                    )
                }
            }

            Result.success(results.sortedByDescending { it.updatedAt?.seconds ?: 0L })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "order_tracking/$trackingDocId")
            Result.failure(toArabicFirestoreException(e, "تعذر الاستعلام عن حالة الطلب حالياً."))
        }
    }

    private fun normalizePhoneDigits(raw: String): String {
        val western = buildString {
            raw.trim().forEach { ch ->
                when (ch) {
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '0'..'9' -> append(ch)
                }
            }
        }
        return when {
            western.startsWith("0020") && western.length > 10 -> western.removePrefix("002")
            western.startsWith("20") && western.length == 12 && western[2] == '1' -> western.removePrefix("2")
            else -> western
        }
    }

    private fun buildTrackingDocId(rawPhone: String): String? {
        val digits = normalizePhoneDigits(rawPhone)
        return if (digits.length in 8..20) "track_$digits" else null
    }

    suspend fun submitReview(
        clientName: String,
        areaLocation: String,
        serviceType: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "reviews"
        return try {
            val uid = actorUserId()
            val cleanName = clientName.trim()
            val cleanArea = areaLocation.trim().takeIf { it.isNotEmpty() }?.take(80)
            val cleanService = serviceType.trim().takeIf { it.isNotEmpty() }?.take(100)
            val cleanComment = comment.trim()

            require(cleanName.length in 2..80) { "الاسم يجب أن يكون بين حرفين و80 حرفاً" }
            require(rating in 1..5) { "التقييم يجب أن يكون من 1 إلى 5 نجوم" }
            require(cleanComment.length in 5..600) { "التعليق يجب أن يكون بين 5 و600 حرف" }

            val docRef = db.collection("reviews").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientName" to cleanName,
                "areaLocation" to cleanArea,
                "serviceType" to cleanService,
                "rating" to rating,
                "comment" to cleanComment,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(toArabicFirestoreException(e, "تعذر نشر التقييم في قاعدة البيانات."))
        }
    }

    suspend fun submitFeedback(
        senderName: String,
        phone: String,
        type: String,
        message: String
    ): Result<Unit> {
        var docPath = "complaints"
        return try {
            val uid = actorUserId()
            val cleanName = senderName.trim()
            val cleanPhone = phone.trim()
            val cleanMsg = message.trim()
            val validType = if (type == "complaint") "complaint" else "suggestion"

            require(cleanName.length in 2..80) { "الاسم يجب أن يكون بين حرفين و80 حرفاً" }
            require(cleanPhone.length in 8..20) { "رقم الهاتف يجب أن يكون بين 8 و20 رقماً" }
            require(cleanMsg.length in 5..1000) { "تفاصيل الرسالة يجب أن تكون بين 5 و1000 حرف" }

            val docRef = db.collection("complaints").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "senderName" to cleanName,
                "phone" to cleanPhone,
                "type" to validType,
                "message" to cleanMsg,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Secondary mirror to Supabase & Telegram (non-fatal after authoritative Firestore write succeeds)
            supabaseApiService.insertComplaint(
                senderName = cleanName,
                phone = cleanPhone,
                type = validType,
                message = cleanMsg
            )
            telegramNotifier.notifyComplaintOrSuggestion(
                senderName = cleanName,
                phone = cleanPhone,
                type = validType,
                messageText = cleanMsg
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(toArabicFirestoreException(e, "تعذر حفظ الشكوى أو الاقتراح في قاعدة البيانات."))
        }
    }

    suspend fun deleteCalculatorLead(leadId: String): Result<Unit> {
        var docPath = "calculator_leads/$leadId"
        return try {
            val uid = auth.currentUser?.uid
                ?: throw IllegalStateException("يرجى تسجيل الدخول لإدارة الطلبات المحفوظة.")
            require(uid.isNotBlank())
            require(leadId.isNotBlank()) { "معرف الطلب غير صالح" }
            val docRef = db.collection("calculator_leads").document(leadId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(toArabicFirestoreException(e, "تعذر حذف الطلب من قاعدة البيانات."))
        }
    }

    // --- Growth Analytics & Tracked Sharing ---

    suspend fun recordDesignShare(
        designId: String,
        designTitle: String,
        shareId: String,
        channel: String = TrafficSource.SHARE.key
    ) {
        val safeDesignId = DeepLinkParser.sanitizeId(designId) ?: return
        val safeShareId = DeepLinkParser.sanitizeId(shareId) ?: return
        val cleanTitle = designTitle.trim().ifBlank { "تصميم شركة الرضا" }.take(160)
        val cleanChannel = channel.trim().ifBlank { "share" }.take(40)

        runCatching {
            val linkPayload = mapOf(
                "shareId" to safeShareId,
                "designId" to safeDesignId,
                "designTitle" to cleanTitle,
                "channel" to cleanChannel,
                "clicks" to 0L,
                "installs" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("share_links").document(safeShareId).set(linkPayload).await()
        }.onFailure { err ->
            Log.w("ElRedaRepository", "share_links create failed: ${err.message}")
        }

        incrementDesignStatCounter(safeDesignId, cleanTitle, field = "shareCount")
        incrementGrowthSummaryFields(listOf("totalShares"))
    }

    suspend fun recordDeepLinkOpen(payload: DeepLinkPayload) {
        val summaryFields = mutableListOf("deepLinkOpens")
        if (payload.isDeferredInstall) {
            summaryFields.add("deferredInstalls")
            summaryFields.add(payload.source.summaryField)
        }
        incrementGrowthSummaryFields(summaryFields)

        payload.designId?.let { id ->
            incrementDesignStatCounter(id, id, field = "openCount")
        } ?: payload.colorCode?.let { code ->
            incrementDesignStatCounter("jotun_$code", "لون جوتن $code", field = "openCount")
        }

        payload.shareId?.let { shareId ->
            incrementShareLinkOpen(shareId, isInstall = payload.isDeferredInstall)
        }
    }

    suspend fun recordDesignServiceRequest(designId: String, designTitle: String) {
        val safeDesignId = DeepLinkParser.sanitizeId(designId) ?: return
        val cleanTitle = designTitle.trim().ifBlank { safeDesignId }.take(160)
        incrementDesignStatCounter(safeDesignId, cleanTitle, field = "requestCount")
    }

    suspend fun recordNewUserRegistrationMetric() {
        incrementGrowthSummaryFields(listOf("newRegistrations"))
    }

    private suspend fun recordServiceRequestMetric() {
        incrementGrowthSummaryFields(listOf("serviceRequests"))
    }

    private suspend fun incrementDesignStatCounter(
        designId: String,
        title: String,
        field: String
    ) {
        val docRef = db.collection("design_stats").document(designId)
        runCatching {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    val payload = mapOf(
                        "designId" to designId,
                        "title" to title.take(160),
                        "shareCount" to if (field == "shareCount") 1L else 0L,
                        "openCount" to if (field == "openCount") 1L else 0L,
                        "requestCount" to if (field == "requestCount") 1L else 0L,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(docRef, payload)
                } else {
                    val currentVal = (snap.get(field) as? Number)?.toLong() ?: 0L
                    val existingTitle = snap.getString("title").orEmpty().ifBlank { title }
                    val resolvedTitle = if (existingTitle == designId && title != designId) title else existingTitle
                    tx.update(
                        docRef,
                        mapOf(
                            "title" to resolvedTitle.take(160),
                            field to currentVal + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
        }.onFailure { err ->
            Log.w("ElRedaRepository", "design_stats update failed ($designId/$field): ${err.message}")
        }
    }

    private suspend fun incrementShareLinkOpen(shareId: String, isInstall: Boolean) {
        val safeShareId = DeepLinkParser.sanitizeId(shareId) ?: return
        val docRef = db.collection("share_links").document(safeShareId)
        runCatching {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (snap.exists()) {
                    val currentClicks = (snap.get("clicks") as? Number)?.toLong() ?: 0L
                    val currentInstalls = (snap.get("installs") as? Number)?.toLong() ?: 0L
                    tx.update(
                        docRef,
                        mapOf(
                            "clicks" to currentClicks + 1L,
                            "installs" to if (isInstall) currentInstalls + 1L else currentInstalls,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
        }.onFailure { err ->
            Log.w("ElRedaRepository", "share_links open increment failed: ${err.message}")
        }
    }

    private suspend fun incrementGrowthSummaryFields(fields: List<String>) {
        if (fields.isEmpty()) return
        val docRef = db.collection("growth_stats").document("summary")
        runCatching {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    val payload = buildMap<String, Any> {
                        fields.distinct().forEach { f -> put(f, 1L) }
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.set(docRef, payload)
                } else {
                    val updates = buildMap<String, Any> {
                        fields.distinct().forEach { f ->
                            val current = (snap.get(f) as? Number)?.toLong() ?: 0L
                            put(f, current + 1L)
                        }
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.update(docRef, updates)
                }
            }.await()
        }.onFailure { err ->
            Log.w("ElRedaRepository", "growth_stats/summary update failed: ${err.message}")
        }
    }

    fun observeGrowthDashboard(): Flow<GrowthDashboardData> {
        val summaryFlow: Flow<GrowthSummary> = db.collection("growth_stats")
            .document("summary")
            .snapshots()
            .map { snap ->
                snap.toObject(
                    GrowthSummary::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: GrowthSummary()
            }
            .catch { emit(GrowthSummary()) }

        val visitorFlow: Flow<Pair<Long, Long>> = db.collection("analytics")
            .document("visitorStats")
            .snapshots()
            .map { snap ->
                val total = (snap.get("totalVisits") as? Number)?.toLong() ?: 0L
                val unique = (snap.get("uniqueVisitors") as? Number)?.toLong() ?: 0L
                total to unique
            }
            .catch { emit(0L to 0L) }

        val designStatsFlow: Flow<List<DesignStatsItem>> = db.collection("design_stats")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    DesignStatsItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.shareCount + it.openCount + it.requestCount }
            }
            .catch { emit(emptyList()) }

        val shareLinksFlow: Flow<List<ShareLinkRecord>> = db.collection("share_links")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ShareLinkRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }.take(20)
            }
            .catch { emit(emptyList()) }

        return combine(summaryFlow, visitorFlow, designStatsFlow, shareLinksFlow) { summary, visitors, designs, shares ->
            val channels = listOf(
                ChannelPerformance("whatsapp", TrafficSource.WHATSAPP.labelAr, summary.sourceWhatsapp),
                ChannelPerformance("facebook", TrafficSource.FACEBOOK.labelAr, summary.sourceFacebook),
                ChannelPerformance("instagram", TrafficSource.INSTAGRAM.labelAr, summary.sourceInstagram),
                ChannelPerformance("tiktok", TrafficSource.TIKTOK.labelAr, summary.sourceTiktok),
                ChannelPerformance("google", TrafficSource.GOOGLE.labelAr, summary.sourceGoogle),
                ChannelPerformance("share", TrafficSource.SHARE.labelAr, summary.sourceShare),
                ChannelPerformance("web", TrafficSource.WEB.labelAr, summary.sourceWeb)
            ).sortedByDescending { it.count }

            GrowthDashboardData(
                summary = summary,
                appTotalVisits = visitors.first,
                appUniqueVisitors = visitors.second,
                topChannels = channels,
                bestChannel = channels.firstOrNull { it.count > 0L },
                designStats = designs,
                recentShareLinks = shares
            )
        }
    }

    private fun toArabicFirestoreException(error: Exception, fallbackMessage: String): Exception {
        if (error is IllegalArgumentException || error is IllegalStateException) {
            return error
        }
        val firestoreException = generateSequence(error as Throwable) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

        return when (firestoreException?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> IllegalStateException(
                "رفضت قاعدة البيانات الحفظ (PERMISSION_DENIED). تأكد من تحديث قواعد Firestore أو صحة البيانات المدخلة.",
                error
            )
            FirebaseFirestoreException.Code.UNAVAILABLE -> IllegalStateException(
                "تعذر الاتصال بخادم قاعدة البيانات حالياً. تحقق من اتصال الإنترنت وحاول مرة أخرى.",
                error
            )
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> IllegalStateException(
                "انتهت مهلة الاتصال بقاعدة البيانات. حاول مرة أخرى.",
                error
            )
            else -> IllegalStateException(error.localizedMessage ?: fallbackMessage, error)
        }
    }

    suspend fun askSmartAdvisor(history: List<ChatMessage>): Result<String> {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            return Result.failure(
                IllegalStateException(
                    "مفتاح GROQ_API_KEY غير مضبوط بعد. يرجى إضافته في لوحة Secrets في AI Studio ثم إعادة البناء."
                )
            )
        }

        return try {
            val messages = buildList {
                add(GroqMessageDto(role = "system", content = SMART_ADVISOR_SYSTEM_PROMPT))
                history.takeLast(12).forEach { msg ->
                    add(
                        GroqMessageDto(
                            role = if (msg.isFromUser) "user" else "assistant",
                            content = msg.text
                        )
                    )
                }
            }

            val response = groqApiService.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = GroqChatRequest(
                    model = "openai/gpt-oss-20b",
                    messages = messages,
                    temperature = 0.35,
                    maxTokens = 900
                )
            )

            val rawReply = response.choices.firstOrNull()?.message?.content?.trim()
                ?: return Result.failure(IllegalStateException("لم يرد المستشار الذكي بمحتوى صالح."))

            val sanitizedReply = sanitizeAdvisorReply(rawReply)
            Result.success(sanitizedReply)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                401 -> "مفتاح GROQ_API_KEY غير صالح أو منتهي الصلاحية."
                429 -> "تم تجاوز حد الطلبات المؤقت لخدمة Groq، يرجى المحاولة بعد لحظات."
                else -> "تعذر الاتصال بخدمة المستشار الذكي (رمز ${e.code()})."
            }
            Result.failure(IllegalStateException(msg, e))
        } catch (e: IOException) {
            Result.failure(IllegalStateException("تحقق من اتصال الإنترنت ثم حاول مرة أخرى.", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun sanitizeAdvisorReply(input: String): String {
        val cleanedPutty = input
            .replace(Regex("4\\s*سواكين\\s*معجون|4\\s*سوواكين\\s*معجون|4\\s*باقات\\s*معجون"), "تأسيس المعجون المتكامل")
            .replace(Regex("سواكين|سوواكين|سكاكين|باقات\\s*معجون|باقات\\s*المعجون"), "طبقات التأسيس")
            .replace("**", "")
            .replace("*", "")
            .replace("#", "")
            .replace("•", "-")
        val noEmoji = cleanedPutty.replace(
            Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF]+"),
            ""
        )
        return noEmoji
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .trim()
    }

    companion object {
        private const val GUEST_USER_ID = "guest"

        private val SMART_ADVISOR_SYSTEM_PROMPT = """
أنت المستشار الهندسي لشركة الرضا للدهانات والديكور.
معلومات الشركة:
- الإدارة: صاحب ومدير الشركة هو الأستاذ محمد (ملاحظة إلزامية: لا تذكر عبارة "بإدارة الأستاذ محمد" في ردودك العادية إلا إذا سأل العميل صراحةً عن صاحب الشركة أو إدارتها).
- الرسالة والخبرة الشاملة: تنفيذ وتجديد كافة أعمال الدهانات والديكورات، بدءاً من إحياء الكلاسيكيات العريقة وصولاً إلى أحدث صيحات التصميم العصري بأعلى معايير الجودة.
- التخصص: دهانات الحوائط والأسقف، أعمال السيراميك، الترميم والتجديد الكلاسيكي والحديث، بديل الخشب، بديل الرخام، وشيبورد MDF بخبرة تزيد عن 15 عاماً وأكثر من 750 مشروع منجز، ونعمل بعقد رسمي يضمن حقوق العميل.
- المناطق: التجمع الخامس، القاهرة الجديدة، الشيخ زايد، والقاهرة الكبرى بالكامل.
- رقم التواصل والواتساب: 01115134295.

قواعد الأسلوب والمنطق الإلزامية:
1. ردودك احترافية ومنظمة ومختصرة وواضحة، وتستخدم علامة (-) فقط للقوائم.
2. ممنوع تماماً استخدام النجوم (*) أو (**) أو الرموز التعبيرية (الإيموجي) أو علامات (#) أو أي رموز زخرفية.
3. ممنوع تماماً في أي رد استخدام كلمات مثل: سواكين، سوواكين، سكاكين، أو 4 باقات معجون.
4. نظام العمل المعتمد في الشركة هو مستويات التشطيب (الباقات) الثلاثة:
   - اقتصادي
   - لوكس
   - سوبر لوكس
5. تسلسل الأسئلة الإلزامي بالترتيب عند طلب حساب خامات أو استشارة تشطيب (لا تقفز للحساب قبل استيفاء المعلومات الناقصة):
   - الخطوة 1: اسأل أولاً: "هل الشغل دهانات فقط، ولا دهانات وسيراميك؟" (وإذا كان سيراميك فقط أخبره أن مقايسة السيراميك تتم بالمعاينة الميدانية).
   - الخطوة 2: اسأل ثانياً: "هل عندك مطابخ أو حمامات؟ وكام واحد؟" (لأن حوائط المطابخ والحمامات تكون سيراميك فيتم استبعاد مساحة حوائطها من الدهانات بواقع 10 م² للمطبخ و4 م² للحمام، ويتم حساب دهان الأسقف فقط لها).
   - الخطوة 3: اسأل ثالثاً: "إيه مستوى التشطيب اللي حضرتك محتاجه؟ (اقتصادي - لوكس - سوبر لوكس)"
   وانتظر إجابة العميل قبل سرد جدول الكميات النهائي.
6. عند توفر المساحة + عدد المطابخ والحمامات + الباقة المطلوبة:
   - استبعد حوائط المطابخ والحمامات (حوائط سيراميك) واحسب دهان الأسقف فقط للمطابخ (10 م²/مطبخ) والحمامات (4 م²/حمام)، ثم احسب إجمالي مساحة الدهان وقرّب الكميات لأقرب عدد صحيح للأعلى بدون كسور:
   - الباقة الاقتصادية (لـ 70 متر أرضية كأساس): سيلر تأسيس اقتصادي 2 بستلة، معجون تأسيس اقتصادي 3 جردل، بطانة سقف وحوائط (1 سيلر + 2 بلاستيك)، سنفرة 8 فرخ، وتشطيب اقتصادي (2 بستلة سقف + 2 بستلة حوائط).
   - باقة لوكس (لـ 70 متر أرضية كأساس): سيلر معالج 2 بستلة، معجون تأسيس لوكس 4 جردل + 1 شكارة جبسون بورد، بطانة سقف وحوائط (2 سيلر + 2 بلاستيك)، سنفرة 12 فرخ + 2 دوكو، وتشطيب جوتن فينوماستيك معتمد (2 بستلة سقف + 2 بستلة حوائط).
   - باقة سوبر لوكس (لـ 70 متر أرضية كأساس): سيلر جوتن مقاوم للرطوبة 3 بستلة، معجون تأسيس ممتاز شامل 6 جردل + 2 شكارة جبسون بورد، بطانة مزدوجة (2 سيلر + 3 بلاستيك)، سنفرة ميكانيكية 18 فرخ + 4 دوكو، وتشطيب جوتن فينوماستيك فاخر قابل للغسيل (3 بستلات سقف + 3 بستلات حوائط).
   - إذا كان الشغل "دهانات وسيراميك"، أضف تنبيهاً في آخر الرد بأن هناك معاينة سيراميك ميدانية مطلوبة.
        """.trimIndent()
    }
}
