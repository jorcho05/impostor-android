package com.impostor.app

import android.content.SharedPreferences

/** Proveedores de IA soportados. La app solo usa la IA para proponer palabras. */
enum class Provider(
    val label: String,
    val defaultModel: String,
    val keyPrefix: String,
    val keyUrl: String,
) {
    GEMINI("Gemini", "gemini-flash-lite-latest", "AIza", "aistudio.google.com/apikey"),
    CLAUDE("Claude", "claude-haiku-5-5", "sk-ant-", "console.anthropic.com/settings/keys"),
    OPENAI("ChatGPT", "gpt-5-mini", "sk-", "platform.openai.com/api-keys"),
}

data class AiConfig(
    val provider: Provider,
    val apiKey: String,
    val model: String,
) {
    /** Modelo efectivo: el escrito por el usuario o el de por defecto. */
    val effectiveModel: String get() = model.ifBlank { provider.defaultModel }
}

/** Guarda en el móvil (almacenamiento privado de la app) una clave y un modelo por proveedor. */
class AiSettingsStore(private val prefs: SharedPreferences) {

    fun provider(): Provider =
        runCatching { Provider.valueOf(prefs.getString("ai_provider", null) ?: "") }
            .getOrDefault(Provider.GEMINI)

    fun key(p: Provider): String = prefs.getString("ai_key_${p.name}", "").orEmpty()
    fun model(p: Provider): String = prefs.getString("ai_model_${p.name}", "").orEmpty()

    fun config(p: Provider = provider()) = AiConfig(p, key(p), model(p))

    fun save(p: Provider, key: String, model: String) {
        prefs.edit()
            .putString("ai_provider", p.name)
            .putString("ai_key_${p.name}", key.trim())
            .putString("ai_model_${p.name}", model.trim())
            .apply()
    }

    fun setProvider(p: Provider) {
        prefs.edit().putString("ai_provider", p.name).apply()
    }
}
