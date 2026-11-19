package com.contaconjunta.core.demo.fakes

import com.contaconjunta.core.demo.domain.DemoProfile
import com.contaconjunta.core.demo.domain.DemoSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeDemoSessionRepository(
    initialProfile: DemoProfile? = null,
) : DemoSessionRepository {
    private val profile = MutableStateFlow(initialProfile)
    var resetCalls: Int = 0
        private set

    override val activeProfile = profile.asStateFlow()

    override suspend fun selectProfile(profile: DemoProfile) {
        this.profile.value = profile
    }

    override suspend fun clearProfile() {
        profile.value = null
    }

    override suspend fun resetDemo() {
        resetCalls += 1
        profile.value = null
    }
}
