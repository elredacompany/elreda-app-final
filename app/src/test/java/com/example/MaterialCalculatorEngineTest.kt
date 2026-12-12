package com.example

import com.example.data.api.MaterialCalculatorEngine
import com.example.data.model.FinishingTier
import com.example.data.model.RoomKind
import com.example.data.model.RoomSpaceInput
import com.example.data.model.WorkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialCalculatorEngineTest {
    @Test
    fun `140 sqm total paint area matches reference quantities across finishing tiers`() {
        val spaces = listOf(
            RoomSpaceInput(
                id = "test_140",
                kind = RoomKind.RECEPTION,
                index = 1,
                lengthMeters = "10",
                widthMeters = "5",
                heightMeters = "3",
                openingsSqm = "0"
            )
        )

        val luxResult = MaterialCalculatorEngine.calculateRooms(spaces, FinishingTier.LUX)
        assertEquals(50.0, luxResult.ceilingTotalSqm, 0.01)
        assertEquals(90.0, luxResult.netWallsTotalSqm, 0.01)
        assertEquals(140.0, luxResult.totalPaintAreaSqm, 0.01)
        assertEquals(FinishingTier.LUX, luxResult.finishTier)

        val luxByName = luxResult.items.associate { it.name to it.quantityText }
        assertEquals("2 بستلة", luxByName["السيلر المعالج"])
        assertEquals("4 جردل معجون تأسيس", luxByName["معجون تأسيس لوكس للحوائط"])
        assertEquals("2 بستلة", luxByName["تشطيب الحوائط (جوتن فينوماستيك)"])

        val superLuxResult = MaterialCalculatorEngine.calculateRooms(spaces, FinishingTier.SUPER_LUX)
        val superByName = superLuxResult.items.associate { it.name to it.quantityText }
        assertEquals("3 بستلة", superByName["سيلر جوتن المقاوم للرطوبة"])
        assertEquals("6 جردل معجون ممتاز", superByName["معجون تأسيس ممتاز (استواء 100%)"])
        assertEquals("3 بستلة", superByName["تشطيب الحوائط (جوتن فينوماستيك فاخر قابل للغسيل)"])

        val economicResult = MaterialCalculatorEngine.calculateRooms(spaces, FinishingTier.ECONOMIC)
        val econByName = economicResult.items.associate { it.name to it.quantityText }
        assertEquals("3 جردل معجون", econByName["معجون تأسيس اقتصادي للحوائط"])
        assertEquals("8 فرخ سنفرة", econByName["السنفرة والتنعيم"])

        listOf(economicResult, luxResult, superLuxResult).forEach { result ->
            val summary = MaterialCalculatorEngine.formatSummary(result)
            assertFalse(summary.contains("سواكين"))
            assertFalse(summary.contains("4 باقات معجون"))
        }
    }

    @Test
    fun `default apartment rooms calculate non-zero ceiling, walls, and scaled materials`() {
        val result = MaterialCalculatorEngine.calculateRooms(
            MaterialCalculatorEngine.defaultSpaces(),
            FinishingTier.LUX
        )
        assertEquals(56.5, result.ceilingTotalSqm, 0.01)
        assertEquals(154.7, result.netWallsTotalSqm, 0.01)
        assertEquals(211.2, result.totalPaintAreaSqm, 0.01)
        val byName = result.items.associate { it.name to it.quantityText }
        assertEquals("3 بستلة", byName["السيلر المعالج"])
        assertEquals("6 جردل معجون تأسيس", byName["معجون تأسيس لوكس للحوائط"])
    }

    @Test
    fun `kitchens and bathrooms exclude ceramic walls and add ceilings only`() {
        val spaces = listOf(
            RoomSpaceInput(
                id = "room_1",
                kind = RoomKind.ROOM,
                index = 1,
                lengthMeters = "4",
                widthMeters = "3",
                heightMeters = "3",
                openingsSqm = "2"
            )
        )
        // Base room: ceiling = 12, walls = 2*(4+3)*3 - 2 = 40
        // 1 kitchen (+10 ceiling only) + 2 bathrooms (+8 ceiling only) = +18 ceiling, walls unchanged (40)
        val result = MaterialCalculatorEngine.calculateRooms(
            spaces = spaces,
            finishTier = FinishingTier.LUX,
            workType = WorkType.PAINTS_AND_CERAMIC,
            kitchensCount = 1,
            bathroomsCount = 2
        )

        assertEquals(30.0, result.ceilingTotalSqm, 0.01)
        assertEquals(40.0, result.netWallsTotalSqm, 0.01)
        assertEquals(70.0, result.totalPaintAreaSqm, 0.01)
        assertEquals(18.0, result.serviceCeilingSqm, 0.01)
        assertEquals(18.0, result.excludedCeramicWallsSqm, 0.01)
        assertTrue(result.requiresCeramicInspection)
        assertTrue(result.items.isNotEmpty())
    }

    @Test
    fun `ceramic only returns empty paint items and field inspection message`() {
        val result = MaterialCalculatorEngine.calculateRooms(
            spaces = MaterialCalculatorEngine.defaultSpaces(),
            finishTier = FinishingTier.SUPER_LUX,
            workType = WorkType.CERAMIC_ONLY,
            kitchensCount = 1,
            bathroomsCount = 1
        )
        assertEquals(0.0, result.totalPaintAreaSqm, 0.01)
        assertTrue(result.items.isEmpty())
        assertTrue(result.requiresCeramicInspection)
        val summary = MaterialCalculatorEngine.formatSummary(result)
        assertTrue(summary.contains("مقايسة السيراميك تتم بالمعاينة الميدانية"))
    }
}
