package com.aetherai.app.data

/** Shared fail-closed expiry rules for owner-approved notification reply actions. */
internal object NotificationReplyExpiryPolicy {
    const val REPLY_HANDLE_TTL_MILLIS: Long = 15L * 60L * 1000L
    const val PENDING_REPLY_APPROVAL_TTL_MILLIS: Long = 15L * 60L * 1000L
    /** Expire at the exact TTL boundary and fail closed if the wall clock moves backwards. */
    fun isExpired(createdAtMillis: Long, nowMillis: Long, ttlMillis: Long): Boolean {
        require(ttlMillis > 0L)
        return nowMillis < createdAtMillis || nowMillis - createdAtMillis >= ttlMillis
    }
}
