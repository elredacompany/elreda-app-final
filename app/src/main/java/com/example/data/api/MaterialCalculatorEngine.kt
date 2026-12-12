package com.example.data.api

import com.example.data.model.FinishingTier
import com.example.data.model.MaterialCalculationResult
import com.example.data.model.MaterialEstimateItem
import com.example.data.model.RoomCalculationSummary
import com.example.data.model.RoomKind
import com.example.data.model.RoomSpaceInput
import com.example.data.model.WorkType
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

object MaterialCalculatorEngine {
    const val REFERENCE_TOTAL_AREA = 140.0
    const val KITCHEN_CEILING_AND_WALL_UNIT_SQM = 10.0
    const val BATHROOM_CEILING_AND_WALL_UNIT_SQM = 4.0

    fun defaultSpaces(): List<RoomSpaceInput> = listOf(
        createRoomSpace(RoomKind.ROOM, 1),
        createRoomSpace(RoomKind.ROOM, 2),
        createRoomSpace(RoomKind.RECEPTION, 1),
        createRoomSpace(RoomKind.HALLWAY, 1)
    )

    fun createRoomSpace(kind: RoomKind, index: Int): RoomSpaceInput {
        val (l, w, h, o) = when (kind) {
            RoomKind.ROOM -> Quad("4", "3.5", "2.8", "2.5")
            RoomKind.RECEPTION -> Quad("6", "4", "2.8", "4")
            RoomKind.HALLWAY -> Quad("3", "1.5", "2.8", "1.5")
        }
        return RoomSpaceInput(
            id = "${kind.name.lowercase()}_$index",
            kind = kind,
            index = index,
            lengthMeters = l,
            widthMeters = w,
            heightMeters = h,
            openingsSqm = o
        )
    }

    fun calculateRooms(
        spaces: List<RoomSpaceInput>,
        finishTier: FinishingTier = FinishingTier.LUX,
        workType: WorkType = WorkType.PAINTS_ONLY,
        kitchensCount: Int = 0,
        bathroomsCount: Int = 0
    ): MaterialCalculationResult {
        val safeKitchens = kitchensCount.coerceAtLeast(0)
        val safeBathrooms = bathroomsCount.coerceAtLeast(0)
        val serviceAreaUnitSum = (safeKitchens * KITCHEN_CEILING_AND_WALL_UNIT_SQM) +
            (safeBathrooms * BATHROOM_CEILING_AND_WALL_UNIT_SQM)

        if (workType == WorkType.CERAMIC_ONLY) {
            return MaterialCalculationResult(
                ceilingTotalSqm = 0.0,
                netWallsTotalSqm = 0.0,
                totalPaintAreaSqm = 0.0,
                finishTier = finishTier,
                workType = workType,
                kitchensCount = safeKitchens,
                bathroomsCount = safeBathrooms,
                serviceCeilingSqm = 0.0,
                excludedCeramicWallsSqm = serviceAreaUnitSum,
                requiresCeramicInspection = true,
                roomSummaries = emptyMap(),
                items = emptyList()
            )
        }

        var ceilingSum = 0.0
        var netWallsSum = 0.0
        val summaries = mutableMapOf<String, RoomCalculationSummary>()

        spaces.forEach { space ->
            val l = parseNum(space.lengthMeters)
            val w = parseNum(space.widthMeters)
            val h = parseNum(space.heightMeters)
            val o = parseNum(space.openingsSqm)

            val ceiling = max(0.0, l * w)
            val perimeter = 2.0 * (l + w)
            val netWalls = max(0.0, perimeter * h - o)
            val total = ceiling + netWalls

            ceilingSum += ceiling
            netWallsSum += netWalls
            summaries[space.id] = RoomCalculationSummary(
                spaceId = space.id,
                ceilingSqm = ceiling,
                netWallsSqm = netWalls,
                totalSqm = total
            )
        }

        // Kitchens & bathrooms: walls are ceramic (excluded from wall paint), ceilings only are painted
        ceilingSum += serviceAreaUnitSum

        val totalPaintArea = ceilingSum + netWallsSum
        fun scale(ref: Int): Int {
            if (totalPaintArea <= 0.0) return 0
            return max(1, ((totalPaintArea / REFERENCE_TOTAL_AREA) * ref).roundToInt())
        }

        val items = if (totalPaintArea <= 0.0) {
            emptyList()
        } else {
            when (finishTier) {
                FinishingTier.ECONOMIC -> listOf(
                    MaterialEstimateItem(
                        name = "سيلر تأسيس اقتصادي",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التأسيس (الباقة الاقتصادية)"
                    ),
                    MaterialEstimateItem(
                        name = "معجون تأسيس اقتصادي للحوائط",
                        quantityText = "${scale(3)} جردل معجون",
                        stage = "كميات التأسيس (الباقة الاقتصادية)"
                    ),
                    MaterialEstimateItem(
                        name = "بطانة السقف والحوائط",
                        quantityText = "${scale(1)} بستلة سيلر + ${scale(2)} بستلة بلاستيك",
                        stage = "كميات التأسيس (الباقة الاقتصادية)"
                    ),
                    MaterialEstimateItem(
                        name = "السنفرة والتنعيم",
                        quantityText = "${scale(8)} فرخ سنفرة",
                        stage = "كميات التأسيس (الباقة الاقتصادية)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب السقف (دهان اقتصادي)",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التشطيب (الباقة الاقتصادية)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب الحوائط (دهان اقتصادي عالي التغطية)",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التشطيب (الباقة الاقتصادية)"
                    )
                )

                FinishingTier.LUX -> listOf(
                    MaterialEstimateItem(
                        name = "السيلر المعالج",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "بطانة السقف",
                        quantityText = "${scale(1)} بستلة سيلر + ${scale(1)} بستلة بلاستيك",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "بطانة الحوائط",
                        quantityText = "${scale(1)} بستلة سيلر + ${scale(1)} بستلة بلاستيك",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "معجون تأسيس لوكس للحوائط",
                        quantityText = "${scale(4)} جردل معجون تأسيس",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "معجون ممتاز (لفواصل جبسون بورد)",
                        quantityText = "${scale(1)} شكارة",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "السنفرة",
                        quantityText = "${scale(12)} فرخ سنفرة + ${scale(2)} فرخ سنفرة دوكو",
                        stage = "كميات التأسيس (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب السقف (جوتن معتمد)",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التشطيب (باقة لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب الحوائط (جوتن فينوماستيك)",
                        quantityText = "${scale(2)} بستلة",
                        stage = "كميات التشطيب (باقة لوكس)"
                    )
                )

                FinishingTier.SUPER_LUX -> listOf(
                    MaterialEstimateItem(
                        name = "سيلر جوتن المقاوم للرطوبة",
                        quantityText = "${scale(3)} بستلة",
                        stage = "كميات التأسيس المكثف (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "بطانة السقف والحوائط المزدوجة",
                        quantityText = "${scale(2)} بستلة سيلر + ${scale(3)} بستلة بلاستيك",
                        stage = "كميات التأسيس المكثف (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "معجون تأسيس ممتاز (استواء 100%)",
                        quantityText = "${scale(6)} جردل معجون ممتاز",
                        stage = "كميات التأسيس المكثف (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "معجون فواصل جبسون بورد معالج",
                        quantityText = "${scale(2)} شكارة",
                        stage = "كميات التأسيس المكثف (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "السنفرة الميكانيكية والتنعيم الفائق",
                        quantityText = "${scale(18)} فرخ سنفرة + ${scale(4)} فرخ سنفرة دوكو",
                        stage = "كميات التأسيس المكثف (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب السقف (جوتن فينوماستيك فاخر)",
                        quantityText = "${scale(3)} بستلة",
                        stage = "كميات التشطيب الفاخر (سوبر لوكس)"
                    ),
                    MaterialEstimateItem(
                        name = "تشطيب الحوائط (جوتن فينوماستيك فاخر قابل للغسيل)",
                        quantityText = "${scale(3)} بستلة",
                        stage = "كميات التشطيب الفاخر (سوبر لوكس)"
                    )
                )
            }
        }

        return MaterialCalculationResult(
            ceilingTotalSqm = ceilingSum,
            netWallsTotalSqm = netWallsSum,
            totalPaintAreaSqm = totalPaintArea,
            finishTier = finishTier,
            workType = workType,
            kitchensCount = safeKitchens,
            bathroomsCount = safeBathrooms,
            serviceCeilingSqm = serviceAreaUnitSum,
            excludedCeramicWallsSqm = serviceAreaUnitSum,
            requiresCeramicInspection = workType == WorkType.PAINTS_AND_CERAMIC,
            roomSummaries = summaries,
            items = items
        )
    }

    fun formatSummary(result: MaterialCalculationResult): String {
        if (result.workType == WorkType.CERAMIC_ONLY) {
            return "نوع الشغل: ${result.workType.labelAr} | مطابخ: ${result.kitchensCount} | حمامات: ${result.bathroomsCount}\nمقايسة السيراميك تتم بالمعاينة الميدانية."
        }
        val c = String.format(Locale.US, "%.1f", result.ceilingTotalSqm)
        val w = String.format(Locale.US, "%.1f", result.netWallsTotalSqm)
        val t = String.format(Locale.US, "%.1f", result.totalPaintAreaSqm)
        val ceramicNote = if (result.requiresCeramicInspection) " | تنبيه: مطلوبة معاينة سيراميك ميدانية" else ""
        val serviceNote = if (result.kitchensCount > 0 || result.bathroomsCount > 0) {
            " | مطابخ: ${result.kitchensCount} وحمامات: ${result.bathroomsCount} (تم استبعاد حوائطها وحساب الأسقف فقط)"
        } else ""
        val header = "نوع الشغل: ${result.workType.labelAr} | الباقة: ${result.finishTier.labelAr} | السقف: $c م² | صافي الحوائط: $w م² | الإجمالي: $t م²$serviceNote$ceramicNote"
        val lines = result.items.joinToString("\n") { "- ${it.name}: ${it.quantityText}" }
        return "$header\n$lines".take(1450)
    }

    private fun parseNum(raw: String): Double {
        return raw.trim()
            .replace("٫", ".")
            .replace(",", ".")
            .toDoubleOrNull()
            ?.coerceAtLeast(0.0) ?: 0.0
    }

    private data class Quad(val l: String, val w: String, val h: String, val o: String)
}
