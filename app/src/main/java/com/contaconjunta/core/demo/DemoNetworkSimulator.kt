package com.contaconjunta.core.demo

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Controllable latency / failure knobs for the in-app mock backend.
 */
@Singleton
class DemoNetworkSimulator @Inject constructor() {
    @Volatile
    var latencyMillis: Long = DEFAULT_LATENCY_MILLIS

    @Volatile
    var forceFailure: Boolean = false

    suspend fun <T> run(block: suspend () -> T): T {
        if (latencyMillis > 0) {
            delay(latencyMillis)
        }
        if (forceFailure) {
            error(FORCED_FAILURE_MESSAGE)
        }
        return block()
    }

    fun cycleLatency(): Long {
        val presets = LATENCY_PRESETS
        val index = presets.indexOf(latencyMillis)
        latencyMillis = if (index < 0 || index >= presets.lastIndex) {
            presets.first()
        } else {
            presets[index + 1]
        }
        return latencyMillis
    }

    companion object {
        const val DEFAULT_LATENCY_MILLIS = 250L
        const val FORCED_FAILURE_MESSAGE = "Demo network failure"
        val LATENCY_PRESETS: List<Long> = listOf(250L, 1_000L, 2_000L)
    }
}
