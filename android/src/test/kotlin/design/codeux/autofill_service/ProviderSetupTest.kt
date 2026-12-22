package design.codeux.autofill_service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderSetupTest {
    @Test fun permanentDetachCancelsOnceAndAllowsAnotherHostToRetry() {
        val setup = ProviderSetup()
        val replies = mutableListOf<Boolean>()
        assertTrue(setup.start { replies.add(it) })
        setup.detach(changingConfiguration = false)
        setup.detach(changingConfiguration = false)
        assertTrue(setup.start { replies.add(it) })
        setup.finish(true)
        assertEquals(listOf(false, true), replies)
    }

    @Test fun rotationPreservesThePendingResultAndRejectsAnOverlappingRequest() {
        val setup = ProviderSetup()
        val replies = mutableListOf<Boolean>()
        assertTrue(setup.start { replies.add(it) })
        setup.detach(changingConfiguration = true)
        assertFalse(setup.start { error("Unexpected second callback") })
        setup.finish(true)
        setup.finish(false)
        assertEquals(listOf(true), replies)
    }
}
