package com.aetherai.app

import android.content.SharedPreferences

internal object AetherSettingsPreferenceWriteLock {
    val monitor = Any()
    @Volatile internal var beforeWriteForTests: (() -> Unit)? = null
    @Volatile internal var beforeLockAttemptForTests: ((Thread) -> Unit)? = null

    /**
     * One reentrant monitor fences credential reads, snapshots, writes and rollback.
     * The optional test observer runs immediately before acquisition so concurrency tests
     * can prove a competing thread is BLOCKED on this exact monitor before releasing a writer.
     */
    internal fun <T> withLock(block: () -> T): T {
        beforeLockAttemptForTests?.invoke(Thread.currentThread())
        return synchronized(monitor) { block() }
    }

    private class LockedSharedPreferences(
        private val delegate: SharedPreferences
    ) : SharedPreferences by delegate {
        override fun edit(): SharedPreferences.Editor = LockedEditor(delegate.edit())
    }

    private class LockedEditor(
        private val delegate: SharedPreferences.Editor
    ) : SharedPreferences.Editor {
        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            delegate.putString(key, value)
            return this
        }

        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            delegate.putStringSet(key, values)
            return this
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            delegate.putInt(key, value)
            return this
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            delegate.putLong(key, value)
            return this
        }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            delegate.putFloat(key, value)
            return this
        }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            delegate.putBoolean(key, value)
            return this
        }

        override fun remove(key: String): SharedPreferences.Editor {
            delegate.remove(key)
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            delegate.clear()
            return this
        }

        override fun commit(): Boolean = AetherSettingsPreferenceWriteLock.withLock {
            AetherSettingsPreferenceWriteLock.beforeWriteForTests?.invoke()
            delegate.commit()
        }

        override fun apply() {
            AetherSettingsPreferenceWriteLock.withLock {
                AetherSettingsPreferenceWriteLock.beforeWriteForTests?.invoke()
                delegate.apply()
            }
        }
    }

    fun wrap(preferences: SharedPreferences): SharedPreferences =
        if (preferences is LockedSharedPreferences) preferences else LockedSharedPreferences(preferences)

    fun commit(editor: SharedPreferences.Editor): Boolean =
        if (editor is LockedEditor) editor.commit() else
            withLock { beforeWriteForTests?.invoke(); editor.commit() }

    fun apply(editor: SharedPreferences.Editor) {
        if (editor is LockedEditor) {
            editor.apply()
        } else {
            withLock { beforeWriteForTests?.invoke(); editor.apply() }
        }
    }

    fun commitBoolean(preferences: SharedPreferences, key: String, value: Boolean): Boolean =
        commit(preferences.edit().putBoolean(key, value))
}
