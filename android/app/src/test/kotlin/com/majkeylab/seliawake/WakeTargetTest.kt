package com.majkeylab.seliawake

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WakeTargetTest {
    @Test
    fun allSupportedSeparatorsProduceTheSamePacket() {
        val bytes = byteArrayOf(2, 17, 34, 51, 68, 85)
        val expected = ByteArray(6) { -1 } + ByteArray(96) { bytes[it % 6] }
        for (mac in listOf("021122334455", "02:11:22:33:44:55", "02-11-22-33-44-55", "02-11:22-33:44-55")) {
            assertArrayEquals(mac, expected, WakeTarget.parse(mac, "192.168.10.255").packet())
        }
    }

    @Test
    fun rejectsIncompletePairsAndInvalidTargets() {
        for (mac in listOf("02:1122:33:44:55", "02::11:22:33:44:55", "00:00:00:00:00:00", "01-11:22-33:44-55")) {
            assertThrows(RelayFailure::class.java) { WakeTarget.parse(mac, "192.168.10.255") }
        }
    }
}
