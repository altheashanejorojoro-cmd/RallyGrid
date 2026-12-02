package com.example

import com.example.data.model.PickleballCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class PickleballPricingTest {

    @Test
    fun daytimePromo_charges150PerHour() {
        val rate = PickleballCatalog.calculateRate(startHour = 9, durationHours = 3)
        assertEquals(3, rate.daytimeHours)
        assertEquals(0, rate.eveningHours)
        assertEquals(450, rate.totalPhp)
        assertEquals(225, rate.depositPhp)
        assertEquals(0, rate.savingsPhp)
    }

    @Test
    fun eveningOneHour_chargesRegular250() {
        val rate = PickleballCatalog.calculateRate(startHour = 17, durationHours = 1)
        assertEquals(0, rate.daytimeHours)
        assertEquals(1, rate.eveningHours)
        assertEquals(250, rate.totalPhp)
        assertEquals(125, rate.depositPhp)
        assertEquals(0, rate.savingsPhp)
    }

    @Test
    fun eveningTwoHours_applies450DealSaving50() {
        val rate = PickleballCatalog.calculateRate(startHour = 18, durationHours = 2)
        assertEquals(2, rate.eveningHours)
        assertEquals(500, rate.regularPricePhp)
        assertEquals(450, rate.totalPhp)
        assertEquals(225, rate.depositPhp)
        assertEquals(50, rate.savingsPhp)
    }

    @Test
    fun eveningThreeOrMoreHours_applies200PerHourDeal() {
        val rate3 = PickleballCatalog.calculateRate(startHour = 19, durationHours = 3)
        assertEquals(750, rate3.regularPricePhp)
        assertEquals(600, rate3.totalPhp)
        assertEquals(300, rate3.depositPhp)
        assertEquals(150, rate3.savingsPhp)

        val rate4 = PickleballCatalog.calculateRate(startHour = 17, durationHours = 4)
        assertEquals(1000, rate4.regularPricePhp)
        assertEquals(800, rate4.totalPhp)
        assertEquals(400, rate4.depositPhp)
        assertEquals(200, rate4.savingsPhp)
    }

    @Test
    fun mixedDayAndEvening_splitsCorrectly() {
        // 4 PM - 7 PM: 1 daytime hr (150) + 2 evening hrs (450 deal) = 600
        val rate = PickleballCatalog.calculateRate(startHour = 16, durationHours = 3)
        assertEquals(1, rate.daytimeHours)
        assertEquals(2, rate.eveningHours)
        assertEquals(600, rate.totalPhp)
        assertEquals(300, rate.depositPhp)
        assertEquals(50, rate.savingsPhp)
    }
}
