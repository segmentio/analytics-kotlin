package com.segment.analytics.kotlin.core

import com.segment.analytics.kotlin.core.utilities.InMemoryStorageProvider
import com.segment.analytics.kotlin.core.utils.TestRunPlugin
import com.segment.analytics.kotlin.core.utils.mockHTTPClient
import com.segment.analytics.kotlin.core.utils.testAnalytics
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventIdentityTest {
    private val tracks = mutableListOf<TrackEvent>()

    private fun TestScope.recordingAnalytics(): Analytics {
        mockHTTPClient()
        val config = Configuration("test", "app", InMemoryStorageProvider(), autoAddSegmentDestination = false)
        val analytics = testAnalytics(config, this, StandardTestDispatcher(testScheduler))
        analytics.add(TestRunPlugin { if (it is TrackEvent) tracks.add(it) })
        runCurrent()
        return analytics
    }

    @Test
    fun `events keep their identity across login and logout before processing`() = runTest {
        val analytics = recordingAnalytics()

        val original = analytics.anonymousId()
        analytics.track("before login")
        analytics.identify("alice")
        analytics.track("checkout")
        analytics.identify("bob")
        analytics.track("purchase")
        val userAtPurchase = analytics.userId()
        analytics.reset()
        val afterLogout = analytics.anonymousId()
        analytics.track("after logout")
        runCurrent()

        assertEquals(4, tracks.size)
        assertEquals(
            mapOf(
                "before login" to ("" to original),
                "checkout" to ("alice" to original),
                "purchase" to ("bob" to original),
                "after logout" to ("" to afterLogout)
            ),
            tracks.associate { it.event to (it.userId to it.anonymousId) }
        )
        assertEquals("bob", userAtPurchase)
        assertNull(analytics.userId())
    }

    @Test
    fun `startup replay preserves anonymous events and does not restore a logged out user`() = runTest {
        val analytics = recordingAnalytics()
        analytics.pauseEventProcessing()
        runCurrent()
        val original = analytics.anonymousId()
        analytics.track("browse")
        runCurrent()
        analytics.identify("alice")
        analytics.track("checkout")
        runCurrent()
        analytics.reset()
        runCurrent()
        assertTrue(tracks.isEmpty())
        analytics.resumeEventProcessing()
        runCurrent()

        assertEquals(2, tracks.size)
        assertEquals(
            mapOf("browse" to ("" to original), "checkout" to ("alice" to original)),
            tracks.associate { it.event to (it.userId to it.anonymousId) }
        )
        assertNull(analytics.userId())
    }
}
