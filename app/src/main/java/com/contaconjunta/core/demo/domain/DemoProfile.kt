package com.contaconjunta.core.demo.domain

/**
 * Demo household roles that share the same in-app mock ledger.
 * Organizador manages settlement rules; Membro registers shared expenses.
 */
enum class DemoProfile(val storageKey: String) {
    ORGANIZER("organizer"),
    MEMBER("member");

    companion object {
        fun fromStorageKey(key: String?): DemoProfile? =
            entries.firstOrNull { it.storageKey == key }
    }
}
