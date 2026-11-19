package com.contaconjunta.core.navigation

import androidx.navigation.NavController
import com.contaconjunta.core.demo.domain.DemoProfile
import kotlinx.serialization.Serializable

@Serializable
data object ProfileSelectionRoute

@Serializable
data object OrganizerHubRoute

@Serializable
data object MemberHubRoute

fun NavController.navigateToProfileHub(profile: DemoProfile) {
    when (profile) {
        DemoProfile.ORGANIZER -> navigate(OrganizerHubRoute) { launchSingleTop = true }
        DemoProfile.MEMBER -> navigate(MemberHubRoute) { launchSingleTop = true }
    }
}
