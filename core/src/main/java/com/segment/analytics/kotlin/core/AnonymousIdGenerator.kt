package com.segment.analytics.kotlin.core

/**
 * Generates the anonymousId: when the instance has none stored yet, and on every [Analytics.reset].
 *
 * The default is a random UUID each time. An app that wants its anonymousId to identify the installation, so that it
 * survives a logout, returns the same stored value instead. Same contract as analytics-swift's `AnonymousIdGenerator`.
 */
fun interface AnonymousIdGenerator {
    fun newAnonymousId(): String
}
