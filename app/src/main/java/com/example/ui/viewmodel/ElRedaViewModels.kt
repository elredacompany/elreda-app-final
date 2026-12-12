package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.CuratedCatalog
import com.example.data.api.DeepLinkPayload
import com.example.data.api.ElRedaRepository
import com.example.data.api.InstallReferrerAttributionManager
import com.example.data.api.MaterialCalculatorEngine
import com.example.data.model.CalculatorLead
import com.example.data.model.ChatMessage
import com.example.data.model.ClientReview
import com.example.data.model.FaqItem
import com.example.data.model.FinishingTier
import com.example.data.model.GalleryProject
import com.example.data.model.GrowthDashboardData
import com.example.data.model.JotunColor
import com.example.data.model.MaterialCalculationResult
import com.example.data.model.OrderTrackingInfo
import com.example.data.model.RoomKind
import com.example.data.model.RoomSpaceInput
import com.example.data.model.UiState
import com.example.data.model.WorkType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface LeadSubmitState {
    data object Idle : LeadSubmitState
    data object Submitting : LeadSubmitState
    data object Success : LeadSubmitState
    data class Error(val message: String) : LeadSubmitState
}

sealed interface OrderTrackingUiState {
    data object Idle : OrderTrackingUiState
    data object Loading : OrderTrackingUiState
    data class Found(val orders: List<OrderTrackingInfo>) : OrderTrackingUiState
    data object NotFound : OrderTrackingUiState
    data class Error(val message: String) : OrderTrackingUiState
}

class ElRedaMainViewModel(
    private val repository: ElRedaRepository,
    private val currentUserId: String?
) : ViewModel() {

    val isGuest: Boolean = currentUserId.isNullOrBlank()

    val jotunColorsState: StateFlow<UiState<List<JotunColor>>> = repository.observeJotunColors(currentUserId)
        .map<List<JotunColor>, UiState<List<JotunColor>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing jotun_colors", rootError)
            emit(UiState.Success(CuratedCatalog.jotunColors))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(CuratedCatalog.jotunColors)
        )

    val galleryState: StateFlow<UiState<List<GalleryProject>>> = repository.observeGalleryProjects(currentUserId)
        .map<List<GalleryProject>, UiState<List<GalleryProject>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing gallery", rootError)
            emit(UiState.Success(CuratedCatalog.PORTFOLIO_ITEMS))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(CuratedCatalog.PORTFOLIO_ITEMS)
        )

    val reviewsState: StateFlow<UiState<List<ClientReview>>> = repository.observeReviews(currentUserId)
        .map<List<ClientReview>, UiState<List<ClientReview>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing reviews", rootError)
            emit(UiState.Success(CuratedCatalog.clientReviews))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(CuratedCatalog.clientReviews)
        )

    val userLeadsState: StateFlow<UiState<List<CalculatorLead>>> = repository.observeUserLeads(currentUserId)
        .map<List<CalculatorLead>, UiState<List<CalculatorLead>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing calculator_leads", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل الطلبات المحفوظة"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val faqItems: List<FaqItem> = CuratedCatalog.faqItems

    private val _selectedFinishingTier = MutableStateFlow(FinishingTier.LUX)
    val selectedFinishingTier: StateFlow<FinishingTier> = _selectedFinishingTier.asStateFlow()

    private val _selectedWorkType = MutableStateFlow(WorkType.PAINTS_ONLY)
    val selectedWorkType: StateFlow<WorkType> = _selectedWorkType.asStateFlow()

    private val _kitchensCount = MutableStateFlow(1)
    val kitchensCount: StateFlow<Int> = _kitchensCount.asStateFlow()

    private val _bathroomsCount = MutableStateFlow(1)
    val bathroomsCount: StateFlow<Int> = _bathroomsCount.asStateFlow()

    private val _roomSpaces = MutableStateFlow(MaterialCalculatorEngine.defaultSpaces())
    val roomSpaces: StateFlow<List<RoomSpaceInput>> = _roomSpaces.asStateFlow()

    private val _calculationResult = MutableStateFlow(
        MaterialCalculatorEngine.calculateRooms(
            spaces = _roomSpaces.value,
            finishTier = _selectedFinishingTier.value,
            workType = _selectedWorkType.value,
            kitchensCount = _kitchensCount.value,
            bathroomsCount = _bathroomsCount.value
        )
    )
    val calculationResult: StateFlow<MaterialCalculationResult> = _calculationResult.asStateFlow()

    private val _leadSubmitState = MutableStateFlow<LeadSubmitState>(LeadSubmitState.Idle)
    val leadSubmitState: StateFlow<LeadSubmitState> = _leadSubmitState.asStateFlow()

    private val _reviewSubmitState = MutableStateFlow<LeadSubmitState>(LeadSubmitState.Idle)
    val reviewSubmitState: StateFlow<LeadSubmitState> = _reviewSubmitState.asStateFlow()

    private val _feedbackSubmitState = MutableStateFlow<LeadSubmitState>(LeadSubmitState.Idle)
    val feedbackSubmitState: StateFlow<LeadSubmitState> = _feedbackSubmitState.asStateFlow()

    private val _orderTrackingState = MutableStateFlow<OrderTrackingUiState>(OrderTrackingUiState.Idle)
    val orderTrackingState: StateFlow<OrderTrackingUiState> = _orderTrackingState.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_bot",
                text = "مرحباً بك في شركة الرضا للدهانات والديكور.\n- تنفيذ وتجديد كافة أعمال الدهانات والديكورات، بدءاً من إحياء الكلاسيكيات العريقة وصولاً إلى أحدث صيحات التصميم العصري بأعلى معايير الجودة.\n- عشان أقدر أساعدك وأحسب لك الخامات بدقة، خلينا نبدأ بالترتيب:\n1- هل الشغل دهانات فقط، ولا دهانات وسيراميك؟\n2- هل عندك مطابخ أو حمامات؟ وكام واحد؟ (عشان نستبعد حوائطها السيراميك ونحسب دهان أسقفها فقط).\n3- إيه مستوى التشطيب المطلوب؟ (اقتصادي - لوكس - سوبر لوكس)",
                isFromUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isBotThinking = MutableStateFlow(false)
    val isBotThinking: StateFlow<Boolean> = _isBotThinking.asStateFlow()

    val growthDashboardState: StateFlow<UiState<GrowthDashboardData>> = repository.observeGrowthDashboard()
        .map<GrowthDashboardData, UiState<GrowthDashboardData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل إحصائيات الانتشار"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private var visitorRecorded = false

    fun recordVisitorEntry(context: Context) {
        if (visitorRecorded) return
        visitorRecorded = true
        viewModelScope.launch {
            repository.recordVisitorStats(context)
        }
    }

    fun recordDeepLinkOpened(payload: DeepLinkPayload) {
        viewModelScope.launch {
            repository.recordDeepLinkOpen(payload)
        }
    }

    fun recordDesignShared(designId: String, designTitle: String, shareId: String) {
        viewModelScope.launch {
            repository.recordDesignShare(
                designId = designId,
                designTitle = designTitle,
                shareId = shareId
            )
        }
    }

    fun recordDesignServiceRequest(designId: String, designTitle: String) {
        viewModelScope.launch {
            repository.recordDesignServiceRequest(designId, designTitle)
        }
    }

    fun recordNewUserRegistration(context: Context) {
        if (InstallReferrerAttributionManager.hasRecordedRegistrationAttribution(context)) return
        InstallReferrerAttributionManager.markRegistrationAttributionRecorded(context)
        viewModelScope.launch {
            repository.recordNewUserRegistrationMetric()
        }
    }

    private fun recalculateMaterials() {
        _calculationResult.value = MaterialCalculatorEngine.calculateRooms(
            spaces = _roomSpaces.value,
            finishTier = _selectedFinishingTier.value,
            workType = _selectedWorkType.value,
            kitchensCount = _kitchensCount.value,
            bathroomsCount = _bathroomsCount.value
        )
    }

    fun selectFinishingTier(tier: FinishingTier) {
        _selectedFinishingTier.value = tier
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun selectWorkType(workType: WorkType) {
        _selectedWorkType.value = workType
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun adjustKitchensCount(delta: Int) {
        _kitchensCount.value = (_kitchensCount.value + delta).coerceIn(0, 20)
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun adjustBathroomsCount(delta: Int) {
        _bathroomsCount.value = (_bathroomsCount.value + delta).coerceIn(0, 20)
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun adjustRoomCount(kind: RoomKind, delta: Int) {
        val current = _roomSpaces.value
        val updated = if (delta > 0) {
            val nextIdx = (current.filter { it.kind == kind }.maxOfOrNull { it.index } ?: 0) + 1
            val newSpace = MaterialCalculatorEngine.createRoomSpace(kind, nextIdx)
            val lastIdxOfKind = current.indexOfLast { it.kind == kind }
            if (lastIdxOfKind >= 0) {
                current.toMutableList().apply { add(lastIdxOfKind + 1, newSpace) }
            } else {
                current + newSpace
            }
        } else if (delta < 0) {
            if (current.size <= 1) return
            val lastIdxOfKind = current.indexOfLast { it.kind == kind }
            if (lastIdxOfKind < 0) return
            current.toMutableList().apply { removeAt(lastIdxOfKind) }
        } else {
            return
        }

        _roomSpaces.value = updated
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun updateRoomField(
        spaceId: String,
        length: String? = null,
        width: String? = null,
        height: String? = null,
        openings: String? = null
    ) {
        val updated = _roomSpaces.value.map { space ->
            if (space.id != spaceId) {
                space
            } else {
                space.copy(
                    lengthMeters = length ?: space.lengthMeters,
                    widthMeters = width ?: space.widthMeters,
                    heightMeters = height ?: space.heightMeters,
                    openingsSqm = openings ?: space.openingsSqm
                )
            }
        }
        _roomSpaces.value = updated
        recalculateMaterials()
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun submitInspectionLead(
        customerName: String,
        phone: String,
        notes: String?,
        attributionSource: String? = null,
        referredDesignId: String? = null
    ) {
        val calc = _calculationResult.value
        val effectiveArea = if (calc.workType == WorkType.CERAMIC_ONLY) {
            (calc.kitchensCount * MaterialCalculatorEngine.KITCHEN_CEILING_AND_WALL_UNIT_SQM +
                calc.bathroomsCount * MaterialCalculatorEngine.BATHROOM_CEILING_AND_WALL_UNIT_SQM)
                .coerceAtLeast(10.0)
        } else {
            calc.totalPaintAreaSqm
        }

        if (effectiveArea <= 0.0) {
            _leadSubmitState.value = LeadSubmitState.Error("يرجى إدخال أبعاد الغرف أولاً قبل إرسال الطلب.")
            return
        }
        val cleanName = customerName.trim().ifBlank { "عميل حاسبة المواد" }
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 8) {
            _leadSubmitState.value = LeadSubmitState.Error("يرجى إدخال رقم هاتف صحيح للتواصل.")
            return
        }

        val summary = MaterialCalculatorEngine.formatSummary(calc)
        viewModelScope.launch {
            _leadSubmitState.value = LeadSubmitState.Submitting
            val result = repository.submitCalculatorLead(
                customerName = cleanName,
                phone = cleanPhone,
                areaSqm = effectiveArea,
                finishTier = _selectedFinishingTier.value.labelAr,
                workType = _selectedWorkType.value.firestoreValue,
                kitchensCount = _kitchensCount.value,
                bathroomsCount = _bathroomsCount.value,
                notes = notes,
                materialsSummary = summary,
                attributionSource = attributionSource,
                referredDesignId = referredDesignId
            )
            _leadSubmitState.value = result.fold(
                onSuccess = { LeadSubmitState.Success },
                onFailure = { error ->
                    LeadSubmitState.Error(error.localizedMessage ?: "تعذر حفظ الطلب، حاول مرة أخرى.")
                }
            )
        }
    }

    fun submitInspectionOrder(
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
    ) {
        viewModelScope.launch {
            _leadSubmitState.value = LeadSubmitState.Submitting
            val result = repository.submitOrder(
                customerName = customerName,
                phone = phone,
                address = address,
                serviceType = serviceType,
                finishTier = finishTier,
                workType = workType,
                kitchensCount = kitchensCount,
                bathroomsCount = bathroomsCount,
                areaSqm = areaSqm,
                colorCode = colorCode,
                preferredDate = preferredDate,
                notes = notes,
                attributionSource = attributionSource,
                referredDesignId = referredDesignId
            )
            _leadSubmitState.value = result.fold(
                onSuccess = { LeadSubmitState.Success },
                onFailure = { error ->
                    LeadSubmitState.Error(error.localizedMessage ?: "تعذر تسجيل طلب المعاينة، حاول مرة أخرى.")
                }
            )
        }
    }

    fun trackOrderByPhone(phone: String) {
        viewModelScope.launch {
            _orderTrackingState.value = OrderTrackingUiState.Loading
            val result = repository.trackOrdersByPhone(phone)
            _orderTrackingState.value = result.fold(
                onSuccess = { orders ->
                    if (orders.isEmpty()) OrderTrackingUiState.NotFound
                    else OrderTrackingUiState.Found(orders)
                },
                onFailure = { err ->
                    OrderTrackingUiState.Error(err.localizedMessage ?: "تعذر البحث عن الطلب حالياً.")
                }
            )
        }
    }

    fun resetOrderTrackingState() {
        _orderTrackingState.value = OrderTrackingUiState.Idle
    }

    fun submitReview(
        clientName: String,
        areaLocation: String,
        serviceType: String,
        rating: Int,
        comment: String
    ) {
        viewModelScope.launch {
            _reviewSubmitState.value = LeadSubmitState.Submitting
            val res = repository.submitReview(clientName, areaLocation, serviceType, rating, comment)
            _reviewSubmitState.value = res.fold(
                onSuccess = { LeadSubmitState.Success },
                onFailure = { LeadSubmitState.Error(it.localizedMessage ?: "تعذر إرسال التقييم") }
            )
        }
    }

    fun submitFeedback(
        senderName: String,
        phone: String,
        type: String,
        message: String
    ) {
        viewModelScope.launch {
            _feedbackSubmitState.value = LeadSubmitState.Submitting
            val res = repository.submitFeedback(senderName, phone, type, message)
            _feedbackSubmitState.value = res.fold(
                onSuccess = { LeadSubmitState.Success },
                onFailure = { LeadSubmitState.Error(it.localizedMessage ?: "تعذر إرسال الرسالة") }
            )
        }
    }

    fun resetLeadSubmitState() {
        _leadSubmitState.value = LeadSubmitState.Idle
    }

    fun resetReviewSubmitState() {
        _reviewSubmitState.value = LeadSubmitState.Idle
    }

    fun resetFeedbackSubmitState() {
        _feedbackSubmitState.value = LeadSubmitState.Idle
    }

    fun deleteLead(leadId: String) {
        viewModelScope.launch {
            repository.deleteCalculatorLead(leadId)
        }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isBotThinking.value) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = text,
            isFromUser = true
        )
        val updatedHistory = _chatMessages.value + userMessage
        _chatMessages.value = updatedHistory
        _isBotThinking.value = true

        viewModelScope.launch {
            val replyResult = repository.askSmartAdvisor(updatedHistory)
            _isBotThinking.value = false
            replyResult.fold(
                onSuccess = { reply ->
                    _chatMessages.update { list ->
                        list + ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = reply,
                            isFromUser = false
                        )
                    }
                },
                onFailure = { err ->
                    _chatMessages.update { list ->
                        list + ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = err.localizedMessage ?: "تعذر الحصول على رد من المستشار حالياً.",
                            isFromUser = false,
                            isError = true
                        )
                    }
                }
            )
        }
    }

    private companion object {
        const val TAG = "ElRedaMainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
