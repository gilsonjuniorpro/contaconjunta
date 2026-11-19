package com.contaconjunta.feature.profileselection

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.demo.fakes.FakeDemoSessionRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSelectionNetworkControlsTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onToggleForceFailure_updatesSimulatorAndUi() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        advanceUntilIdle()

        viewModel.onToggleForceFailure()

        assertThat(simulator.forceFailure).isTrue()
        assertThat(viewModel.uiState.value.forceFailure).isTrue()
    }

    @Test
    fun onToggleHighLatency_cyclesBetweenDefaultAndTwoSeconds() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = DemoNetworkSimulator.DEFAULT_LATENCY_MILLIS
        }
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        advanceUntilIdle()

        viewModel.onToggleHighLatency()
        assertThat(simulator.latencyMillis).isEqualTo(2_000L)
        assertThat(viewModel.uiState.value.latencyMillis).isEqualTo(2_000L)

        viewModel.onToggleHighLatency()
        assertThat(simulator.latencyMillis).isEqualTo(DemoNetworkSimulator.DEFAULT_LATENCY_MILLIS)
    }

    @Test
    fun onResetDemo_clearsSessionViaRepository() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository()
        val viewModel = ProfileSelectionViewModel(repository, DemoNetworkSimulator())
        advanceUntilIdle()

        viewModel.onResetDemo()
        advanceUntilIdle()

        assertThat(repository.resetCalls).isEqualTo(1)
        assertThat(repository.activeProfile.value).isNull()
    }
}
