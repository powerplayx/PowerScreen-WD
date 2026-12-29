package com.powerscreen.wd.gesture

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Tests the production process/SDK predicates without invoking Android process APIs. */
class GestureSessionProcessTest {
    @Test
    fun onlyExactFullyQualifiedBrokerProcessSkipsDefaultInitialization() {
        assertThat(PictureGestureProtection.isBrokerProcess("com.powerscreen.wd:gesture_slot_a")).isTrue()
        assertThat(PictureGestureProtection.isBrokerProcess("com.powerscreen.wd:gesture_slot_b")).isTrue()
        listOf(null, "com.powerscreen.wd", "com.powerscreen.wd:wfd", ":gesture_slot_a",
            "other.app:gesture_slot_a", "com.powerscreen.wd:gesture_slot_a_extra",
            "com.powerscreen.wd:gesture_session").forEach { name ->
            assertThat(PictureGestureProtection.isBrokerProcess(name)).isFalse()
        }
    }

    @Test
    fun retirementRequiresExactProcessAndItsExpectedNormalAppUid() {
        listOf("com.powerscreen.wd:gesture_slot_a", "com.powerscreen.wd:gesture_slot_b").forEach { name ->
            assertThat(GestureSessionProcess.permitsRetirement(name, 10_123, 10_123)).isTrue()
            assertThat(GestureSessionProcess.permitsRetirement(name, 110_123, 110_123)).isTrue()
            assertThat(GestureSessionProcess.permitsRetirement(name, 10_123, 10_124)).isFalse()
        }
        assertThat(GestureSessionProcess.permitsRetirement("com.powerscreen.wd", 10_123, 10_123)).isFalse()
        assertThat(GestureSessionProcess.permitsRetirement("other.app:gesture_slot_a", 10_123, 10_123)).isFalse()
        assertThat(GestureSessionProcess.permitsRetirement("com.powerscreen.wd:gesture_session", 10_123, 10_123)).isFalse()
        assertThat(GestureSessionProcess.permitsRetirement(null, 10_123, 10_123)).isFalse()
    }

    @Test
    fun privilegedAndIsolatedUidCannotAuthorizeRetirement() {
        listOf(0, 1_000, 2_000, 9_999, 99_000, 199_999, -1).forEach { uid ->
            listOf("com.powerscreen.wd:gesture_slot_a", "com.powerscreen.wd:gesture_slot_b").forEach { name ->
                assertThat(GestureSessionProcess.permitsRetirement(name, uid, uid)).isFalse()
            }
        }
    }

    @Test
    fun sdkEstablishesOnlyMinEligibilityNotAnOpenSessionCertificate() {
        listOf(34, 35, 36, 37).forEach { sdk -> assertThat(GestureSessionProcess.supportsSdk(sdk)).isTrue() }
        listOf(-1, 0, 33).forEach { sdk -> assertThat(GestureSessionProcess.supportsSdk(sdk)).isFalse() }
    }

    @Test
    fun eachSlotOwnsADistinctWatchdogProcessSuffix() {
        assertThat(BrokerSlot.A.watchdogProcessSuffix()).isEqualTo("gesture_lease_a")
        assertThat(BrokerSlot.B.watchdogProcessSuffix()).isEqualTo("gesture_lease_b")
        assertThat(BrokerSlot.A.watchdogProcessSuffix()).isNotEqualTo(BrokerSlot.B.watchdogProcessSuffix())
    }
}
