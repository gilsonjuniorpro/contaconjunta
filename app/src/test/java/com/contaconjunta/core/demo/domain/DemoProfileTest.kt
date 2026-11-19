package com.contaconjunta.core.demo.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoProfileTest {

    @Test
    fun fromStorageKey_mapsKnownKeys() {
        assertThat(DemoProfile.fromStorageKey("organizer")).isEqualTo(DemoProfile.ORGANIZER)
        assertThat(DemoProfile.fromStorageKey("member")).isEqualTo(DemoProfile.MEMBER)
    }

    @Test
    fun fromStorageKey_returnsNullForUnknownOrMissingKeys() {
        assertThat(DemoProfile.fromStorageKey(null)).isNull()
        assertThat(DemoProfile.fromStorageKey("")).isNull()
        assertThat(DemoProfile.fromStorageKey("admin")).isNull()
    }

    @Test
    fun storageKeys_areStableForDemoPersistence() {
        assertThat(DemoProfile.ORGANIZER.storageKey).isEqualTo("organizer")
        assertThat(DemoProfile.MEMBER.storageKey).isEqualTo("member")
    }
}
