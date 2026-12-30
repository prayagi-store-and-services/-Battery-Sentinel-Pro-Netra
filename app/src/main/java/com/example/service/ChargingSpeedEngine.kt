package com.example.service

import com.example.model.CanonicalChargingSpeed
import kotlin.math.abs

data class SpeedEngineResult(
    val rawPowerWatts: Float?,
    val consumptionPowerWatts: Float?,
    val speedCategory: CanonicalChargingSpeed,
    val announcementCategory: CanonicalChargingSpeed,
    val estimatedStoredEnergyRateWatts: Float? = null,
    /** True when the counter-derived rate was rejected as implausible against the electrical reading. */
    val counterRateRejected: Boolean = false
)

class ChargingSpeedEngine {
    private val energyPolicy = EnergyCounterSpeedPolicy()

    companion object {
        /** Below this electrical reading the cross-check is too noisy to judge the counter rate. */
        const val MIN_ELECTRICAL_WATTS_FOR_CHECK = 2.0f

        /** A counter rate under one tenth of the electrical rate cannot be the same charge rate. */
        const val MIN_COUNTER_TO_ELECTRICAL_RATIO = 0.1

        /**
         * BATTERY_PROPERTY_CURRENT_NOW is specified in microamps, but some devices report milliamps.
         * During active charging or discharging, a magnitude of 2000..19999 is treated as
         * milliamps (2-20 A); as microamps it would be a 2-20 mA trickle. This is an OEM heuristic,
         * not a guaranteed unit detector. Everything else is treated as microamps.
         */
        fun normalizeToMilliAmps(raw: Int, activeCurrentFlow: Boolean, charging: Boolean = false): Int {
            val mag = abs(raw.toLong())
            // While the phone is confirmed charging, a microamp reading below 20 mA is not a real charge
            // current, so 1..19999 is milliamps. This covers milliamp phones charging under 2 A, which
            // the older 2000..19999 rule read as a 1 mA trickle.
            val lowest = if (charging) 1L else 2000L
            return if (activeCurrentFlow && mag in lowest..19999L) raw else raw / 1000
        }
    }

    fun normalizeToMilliAmps(raw: Int, activeCurrentFlow: Boolean, charging: Boolean = false): Int =
        ChargingSpeedEngine.normalizeToMilliAmps(raw, activeCurrentFlow, charging)

    @Synchronized
    fun calculate(
        isCharging: Boolean?,
        voltageMv: Int?,
        currentMa: Int?,
        isDischarging: Boolean = false,
        energyCounterNwh: Long? = null,
        observedAtElapsedMillis: Long? = null,
        isFull: Boolean = false
    ): SpeedEngineResult {
        val batteryPowerWatts = if (voltageMv != null && currentMa != null) {
            (voltageMv.toFloat() * currentMa.toFloat()) / 1_000_000f
        } else null

        // Current sign conventions vary by OEM. The canonical battery status determines
        // direction; voltage × current magnitude determines the observed battery-side power.
        // This is battery-terminal power, not a claim about the charger's advertised wattage.
        val observedPowerWatts = batteryPowerWatts?.let { abs(it) }
        val rawPowerWatts = when {
            isCharging == true -> observedPowerWatts
            isDischarging -> observedPowerWatts
            else -> null
        }

        // On discharge, expose the same observed battery-side draw as consumption power.
        // Never derive a discharge value from a stale charging sample.
        val consumptionWatts = if (isDischarging) observedPowerWatts else null

        val energyReading = energyPolicy.observe(isCharging == true && !isFull,
            energyCounterNwh, observedAtElapsedMillis)
        // The counter-derived rate is the only speed source, but an OEM can report ENERGY_COUNTER
        // in the wrong unit (for example microwatt-hours instead of nanowatt-hours) or with a
        // resolution too coarse for a 10-second window. Such a reading is off by orders of
        // magnitude from the battery-side voltage x current measurement on the same sample, so
        // it must not be published as a real "Slow" classification. Reject it instead; the
        // electrical measurement stays a power reading and is still not used as a speed source.
        val counterRejected = energyReading.watts != null && observedPowerWatts != null &&
            observedPowerWatts >= MIN_ELECTRICAL_WATTS_FOR_CHECK &&
            energyReading.watts < observedPowerWatts * MIN_COUNTER_TO_ELECTRICAL_RATIO

        val speedCategory = if (counterRejected) CanonicalChargingSpeed.UNAVAILABLE else when (energyReading.speed) {
            EnergySpeed.SLOW -> CanonicalChargingSpeed.SLOW
            EnergySpeed.NORMAL -> CanonicalChargingSpeed.NORMAL
            EnergySpeed.FAST -> CanonicalChargingSpeed.FAST
            EnergySpeed.ULTRA_FAST -> CanonicalChargingSpeed.ULTRA_FAST
            EnergySpeed.HYPER_FAST -> CanonicalChargingSpeed.HYPER_FAST
            EnergySpeed.EXTREME_FAST -> CanonicalChargingSpeed.EXTREME_FAST
            null -> CanonicalChargingSpeed.UNAVAILABLE
        }

        return SpeedEngineResult(
            rawPowerWatts = rawPowerWatts,
            consumptionPowerWatts = consumptionWatts,
            speedCategory = speedCategory,
            announcementCategory = speedCategory,
            estimatedStoredEnergyRateWatts = energyReading.watts?.toFloat().takeUnless { counterRejected },
            counterRateRejected = counterRejected
        )
    }
}
