/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.data

import com.tencent.mmkv.MMKV

/** Typed storage boundary for settings; production persists through MMKV. */
interface SettingsStorage {
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getInt(key: String, defaultValue: Int): Int
    fun getString(key: String, defaultValue: String): String
    fun put(key: String, value: Any)
    fun contains(key: String): Boolean
}

private class MmkvSettingsStorage(private val mmkv: MMKV) : SettingsStorage {
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        mmkv.decodeBool(key, defaultValue)

    override fun getInt(key: String, defaultValue: Int): Int =
        mmkv.decodeInt(key, defaultValue)

    override fun getString(key: String, defaultValue: String): String =
        mmkv.decodeString(key, defaultValue) ?: defaultValue

    override fun put(key: String, value: Any) {
        when (value) {
            is Boolean -> mmkv.encode(key, value)
            is Int -> mmkv.encode(key, value)
            is Long -> mmkv.encode(key, value)
            is Float -> mmkv.encode(key, value)
            is String -> mmkv.encode(key, value)
            else -> throw IllegalArgumentException("Unsupported setting type: ${value::class}")
        }
    }

    override fun contains(key: String): Boolean = mmkv.containsKey(key)
}

internal fun defaultSettingsStorage(): SettingsStorage =
    MmkvSettingsStorage(MMKV.mmkvWithID("eclipse_settings", MMKV.SINGLE_PROCESS_MODE))
