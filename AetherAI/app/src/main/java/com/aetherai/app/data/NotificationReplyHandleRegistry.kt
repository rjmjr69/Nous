package com.aetherai.app.data

/**
 * Bounded, expiring, one-shot registry for short-lived notification reply handles.
 * Values are process-local and are never persisted.
 */
internal class NotificationReplyHandleRegistry<T>(
    private val maxEntries: Int,
    private val ttlMillis: Long,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private data class Entry<T>(val value: T, val createdAtMillis: Long)

    private val entries = LinkedHashMap<String, Entry<T>>()

    init {
        require(maxEntries > 0)
        require(ttlMillis > 0L)
    }

    @Synchronized
    fun put(key: String, value: T) {
        require(key.isNotBlank())
        pruneExpired()
        entries.remove(key)
        entries[key] = Entry(value, clock())
        while (entries.size > maxEntries) {
            val oldestKey = entries.keys.firstOrNull() ?: break
            entries.remove(oldestKey)
        }
    }

    @Synchronized
    fun get(key: String): T? {
        pruneExpired()
        return entries[key]?.value
    }

    /** Atomically returns and removes a value so an approval cannot be replayed. */
    @Synchronized
    fun take(key: String): T? {
        pruneExpired()
        return entries.remove(key)?.value
    }

    @Synchronized
    fun remove(key: String): T? = entries.remove(key)?.value

    @Synchronized
    fun clear() {
        entries.clear()
    }

    @Synchronized
    fun size(): Int {
        pruneExpired()
        return entries.size
    }

    private fun pruneExpired() {
        val now = clock()
        val iterator = entries.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next().value
            if (NotificationReplyExpiryPolicy.isExpired(entry.createdAtMillis, now, ttlMillis)) iterator.remove()
        }
    }
}
