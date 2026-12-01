package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.model.EnvironmentalHeatDiagnosis
import com.example.service.ThermalCauseInvestigator
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ThermalDiagnosisFiniteInputTest {
    private fun investigator() = ThermalCauseInvestigator(ApplicationProvider.getApplicationContext<Application>())

    @Test fun nanBatteryCannotReportNormalContext() {
        assertEquals(EnvironmentalHeatDiagnosis.INSUFFICIENT_SENSOR_DATA,
            investigator().diagnoseThermalCause(Float.NaN).state)
    }
    @Test fun infiniteBatteryCannotAttributeInternalHeat() {
        for (battery in listOf(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            assertEquals(EnvironmentalHeatDiagnosis.INSUFFICIENT_SENSOR_DATA,
                investigator().diagnoseThermalCause(battery).state)
        }
    }
    @Test fun missingAmbientReadingIsTruthfullyUnavailable() {
        // Weather input removed (1 Dec 2026, owner-approved M1): ambient comes only
        // from the device ambient sensor. With no sensor reading the diagnosis must
        // stay unavailable instead of fabricating an environmental heat cause.
        assertEquals(EnvironmentalHeatDiagnosis.INSUFFICIENT_SENSOR_DATA,
            investigator().diagnoseThermalCause(42f).state)
        assertEquals(EnvironmentalHeatDiagnosis.INSUFFICIENT_SENSOR_DATA,
            investigator().diagnoseThermalCause(42f, isCharging = true).state)
        assertEquals(EnvironmentalHeatDiagnosis.INSUFFICIENT_SENSOR_DATA,
            investigator().diagnoseThermalCause(42f, isHeavyLoad = true).state)
    }
}
