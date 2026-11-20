package com.contaconjunta.core.demo

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoNetworkSimulatorLatencyTest {

    @Test
    fun cycleLatency_walksThroughPresets() {
        val simulator = DemoNetworkSimulator()
        assertThat(simulator.latencyMillis).isEqualTo(250L)
        assertThat(simulator.cycleLatency()).isEqualTo(1_000L)
        assertThat(simulator.cycleLatency()).isEqualTo(2_000L)
        assertThat(simulator.cycleLatency()).isEqualTo(250L)
    }
}
