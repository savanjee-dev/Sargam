package com.metrolist.shared.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ReleaseVersionTest {
    @Test
    fun parsesSurSargamBuildReleaseTags() {
        assertEquals("1.0.0", releaseVersionFromTag("sursargam-1.0.0-build-190"))
        assertEquals("1.1.0-beta.2", releaseVersionFromTag("sursargam-1.1.0-beta.2-build-220"))

        val stable = assertNotNull(ReleaseVersion.parse(releaseVersionFromTag("sursargam-1.0.0-build-190")))
        assertTrue(stable.prerelease.isEmpty())
    }

    @Test
    fun acceptsOnlySurSargamReleaseTags() {
        assertTrue(isSurSargamReleaseTag("sursargam-1.0.3-build-233"))
        assertTrue(isSurSargamReleaseTag("sursargam-1.1.0-beta.2-build-234"))
        assertFalse(isSurSargamReleaseTag("sursargam-14.1.0-build-164"))
        assertFalse(isSurSargamReleaseTag("v14.1.0"))
        assertFalse(isSurSargamReleaseTag("nightly"))
    }

    @Test
    fun preservesPlainSemanticVersionTags() {
        assertEquals("1.2.3", releaseVersionFromTag("v1.2.3"))
    }
}
