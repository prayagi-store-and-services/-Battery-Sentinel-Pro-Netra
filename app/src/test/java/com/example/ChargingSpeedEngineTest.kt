package com.example.service

import com.example.model.CanonicalChargingSpeed
import org.junit.Test
import org.junit.Assert.*

class ChargingSpeedEngineTest {

    private val engine = ChargingSpeedEngine()

    @Test
    fun testChargingSpeedThresholds() {
        // Positive CURRENT_NOW sign convention.
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, 1000).speedCategory) // 4W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, 1500).speedCategory) // 6W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, 3000).speedCategory) // 12W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, 6000).speedCategory) // 24W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, 10000).speedCategory) // 40W
    }

    @Test
    fun chargingSpeedUsesCurrentMagnitudeWhenDeviceReportsNegativeChargingCurrent() {
        // Some device fuel-gauge implementations report charging current with a negative sign.
        // When Android confirms charging, the sign must not collapse the calculated power to 0W.
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, -1000).speedCategory) // 4W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, -1500).speedCategory) // 6W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, -3000).speedCategory) // 12W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, -6000).speedCategory) // 24W
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, -10000).speedCategory) // 40W
    }

    @Test
    fun negativeCurrentDuringConfirmedChargingIsNotMisreportedAsPhoneConsumption() {
        val result = engine.calculate(true, 4000, -3000)
        assertEquals(12.0f, result.rawPowerWatts!!, 0.001f)
        assertNull(result.consumptionPowerWatts)
    }

    @Test
    fun dischargeCurrentReportedInMilliampsIsNotScaledAsMicroamps() {
        assertEquals(-3_000, engine.normalizeToMilliAmps(-3_000, activeCurrentFlow = true))
        val result = engine.calculate(
            isCharging = false,
            voltageMv = 4_000,
            currentMa = engine.normalizeToMilliAmps(-3_000, activeCurrentFlow = true),
            isDischarging = true
        )
        assertEquals(12.0f, result.rawPowerWatts!!, 0.001f)
    }

    @Test
    fun dischargePowerIsLivePositiveMagnitudeRegardlessOfOemCurrentSign() {
        val negativeCurrent = engine.calculate(
            isCharging = false,
            voltageMv = 4_000,
            currentMa = -750,
            isDischarging = true
        )
        assertEquals(3.0f, negativeCurrent.rawPowerWatts!!, 0.001f)
        assertEquals(3.0f, negativeCurrent.consumptionPowerWatts!!, 0.001f)
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, negativeCurrent.speedCategory)

        val positiveCurrent = engine.calculate(
            isCharging = false,
            voltageMv = 4_000,
            currentMa = 750,
            isDischarging = true
        )
        assertEquals(3.0f, positiveCurrent.rawPowerWatts!!, 0.001f)
        assertEquals(3.0f, positiveCurrent.consumptionPowerWatts!!, 0.001f)
    }

    @Test
    fun milliampDevicesAreNotReadAsMicroamps() {
        assertEquals(3000, engine.normalizeToMilliAmps(3000, true))        // reported in mA
        assertEquals(3000, engine.normalizeToMilliAmps(3_000_000, true))   // reported in uA
        assertEquals(3, engine.normalizeToMilliAmps(3000, false))          // not actively charging: uA
        assertEquals(-3000, engine.normalizeToMilliAmps(-3000, true))
        // No ENERGY_COUNTER observations were supplied; electrical power is not a speed fallback.
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, engine.calculate(true, 4000, engine.normalizeToMilliAmps(-3000, true)).speedCategory)
    }

    /** Feeds one counter observation per second for 20 s plus a final sample, as the policy needs. */
    private fun feedCounter(engine: ChargingSpeedEngine, stepPerSecondNwh: Long, voltageMv: Int, currentMa: Int): com.example.service.SpeedEngineResult {
        var result = engine.calculate(true, voltageMv, currentMa, energyCounterNwh = 1_000_000_000L, observedAtElapsedMillis = 0L)
        for (second in 1L..22L) {
            result = engine.calculate(
                true, voltageMv, currentMa,
                energyCounterNwh = 1_000_000_000L + second * stepPerSecondNwh,
                observedAtElapsedMillis = second * 1000L
            )
        }
        return result
    }

    @Test
    fun counterRateFarBelowTheElectricalReadingIsRejectedInsteadOfLabelledSlow() {
        // An OEM counter in the wrong unit (or too coarse for a 10 s window) reports about 0.9 W
        // while the battery-side measurement on the same sample is 12 W. That is not a real slow
        // charge, so the classification must stay unavailable rather than claim Slow.
        val result = feedCounter(engine, stepPerSecondNwh = 250_000L, voltageMv = 4_000, currentMa = 3_000)
        assertEquals(12.0f, result.rawPowerWatts!!, 0.001f)
        assertTrue(result.counterRateRejected)
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, result.speedCategory)
        assertEquals(CanonicalChargingSpeed.UNAVAILABLE, result.announcementCategory)
        assertNull(result.estimatedStoredEnergyRateWatts)
    }

    @Test
    fun counterRateConsistentWithTheElectricalReadingKeepsItsOwnCategory() {
        // 2.5 mWh/s is 9 W, against a 12 W battery-side reading: plausible, so it stays Normal.
        val result = feedCounter(engine, stepPerSecondNwh = 2_500_000L, voltageMv = 4_000, currentMa = 3_000)
        assertFalse(result.counterRateRejected)
        assertEquals(CanonicalChargingSpeed.NORMAL, result.speedCategory)
        assertEquals(9.0f, result.estimatedStoredEnergyRateWatts!!, 0.001f)
    }

    @Test
    fun lowElectricalReadingDoesNotTriggerTheCrossCheck() {
        // 4 V x 250 mA = 1 W is too small to judge the counter rate, so nothing is rejected.
        val result = feedCounter(engine, stepPerSecondNwh = 250_000L, voltageMv = 4_000, currentMa = 250)
        assertFalse(result.counterRateRejected)
    }
}
