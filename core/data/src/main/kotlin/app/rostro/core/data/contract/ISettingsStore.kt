package app.rostro.core.data.contract

interface ISettingsStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}
