package com.impostor.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

/**
 * La IA solo propone una lista de palabras. La categoría y la palabra final
 * las elige la app al azar, evitando las usadas recientemente.
 */
object WordGenerator {

    private val random = SecureRandom()

    /** Si el usuario no fija un modelo de Gemini, se prueban estos en orden. */
    private val geminiFallbacks = listOf(
        "gemini-flash-lite-latest",
        "gemini-3.5-flash-lite",
        "gemini-flash-latest",
    )

    private val categories = listOf(
        "alimentos", "frutas", "verduras", "postres y dulces", "bebidas", "platos de comida",
        "animales domésticos", "animales salvajes", "animales marinos", "aves", "insectos",
        "objetos de la casa", "muebles", "electrodomésticos", "utensilios de cocina",
        "herramientas", "ropa", "calzado", "complementos y accesorios", "material escolar y de oficina",
        "medios de transporte", "partes de un coche", "profesiones y oficios", "deportes",
        "material deportivo", "instrumentos musicales", "juguetes", "juegos de mesa y de calle",
        "lugares de una ciudad", "edificios", "paisajes y elementos de la naturaleza",
        "fenómenos meteorológicos", "plantas y flores", "árboles", "partes del cuerpo",
        "objetos de baño e higiene", "tecnología y aparatos", "objetos de playa",
        "objetos de camping", "cosas de una fiesta", "cosas de Navidad", "cosas de un hospital",
        "cosas de un colegio", "cosas de un supermercado", "cosas de un aeropuerto",
        "cosas del espacio y el universo", "materiales (madera, metal...)", "formas y figuras",
        "emociones y sentimientos", "acciones cotidianas (verbos sustantivados)",
        "seres fantásticos y mitológicos (genéricos, sin nombre propio)", "piedras y minerales",
        "objetos antiguos", "cosas de un jardín", "cosas de una granja", "prendas de invierno",
    )

    class GenerationException(message: String) : Exception(message)

    suspend fun generate(config: AiConfig, recent: Collection<String>): String = withContext(Dispatchers.IO) {
        if (config.apiKey.isBlank()) {
            throw GenerationException("No has configurado ninguna clave API de ${config.provider.label}.")
        }
        val category = categories[random.nextInt(categories.size)]
        val prompt = buildPrompt(category, recent)

        val models = when {
            config.model.isNotBlank() -> listOf(config.model)
            config.provider == Provider.GEMINI -> geminiFallbacks
            else -> listOf(config.provider.defaultModel)
        }

        val recentNorm = recent.map { normalize(it) }.toSet()
        var lastError = "No se pudo generar la palabra."

        for (model in models) {
            try {
                val raw = when (config.provider) {
                    Provider.GEMINI -> callGemini(config.apiKey, model, prompt)
                    Provider.CLAUDE -> callClaude(config.apiKey, model, prompt)
                    Provider.OPENAI -> callOpenAi(config.apiKey, model, prompt)
                }
                val candidates = parse(raw)
                val fresh = candidates.filter { normalize(it) !in recentNorm }
                val pool = fresh.ifEmpty { candidates }
                if (pool.isNotEmpty()) return@withContext pool[random.nextInt(pool.size)]
                lastError = "La IA no devolvió palabras válidas."
            } catch (e: GenerationException) {
                lastError = e.message ?: lastError
            } catch (e: java.io.IOException) {
                lastError = "Sin conexión a internet o la IA no responde."
            } catch (e: Exception) {
                lastError = "Error inesperado: ${e.message}"
            }
        }
        throw GenerationException(lastError)
    }

    private fun buildPrompt(category: String, recent: Collection<String>): String {
        val avoid = if (recent.isEmpty()) "" else
            "\nNo incluyas ninguna de estas: ${recent.take(40).joinToString(", ")}."
        return """
            Estamos jugando al juego del impostor. Escribe 20 palabras en español, todas distintas,
            de la categoría: $category.
            Reglas:
            - Sustantivos comunes, en singular, de una o como mucho dos palabras.
            - Que cualquier persona las conozca.
            - PROHIBIDO: nombres propios, personas reales o famosas, actores, personajes,
              películas, series, libros, canciones, marcas, empresas, equipos, ciudades o países.
            - Mezcla palabras fáciles y algo menos obvias.$avoid
            Responde SOLO con las palabras, una por línea, sin números, viñetas ni explicaciones.
        """.trimIndent()
    }

    /* ----------------------------- Proveedores ----------------------------- */

    private fun callGemini(key: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            .put("generationConfig", JSONObject().put("temperature", 1.0).put("maxOutputTokens", 600))
        val json = post(
            "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent",
            mapOf("x-goog-api-key" to key),
            body,
            "Gemini",
        )
        val parts = json.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts")
        return (0 until parts.length()).joinToString("\n") { parts.getJSONObject(it).optString("text") }
    }

    private fun callClaude(key: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 600)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        val json = post(
            "https://api.anthropic.com/v1/messages",
            mapOf("x-api-key" to key, "anthropic-version" to "2023-06-01"),
            body,
            "Claude",
        )
        val content = json.getJSONArray("content")
        return (0 until content.length())
            .map { content.getJSONObject(it) }
            .filter { it.optString("type") == "text" }
            .joinToString("\n") { it.optString("text") }
    }

    private fun callOpenAi(key: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put("model", model)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        // Los modelos de razonamiento (gpt-5*, o*) van más rápido con poco esfuerzo.
        if (model.startsWith("gpt-5") || model.matches(Regex("^o\\d.*"))) body.put("reasoning_effort", "low")
        val json = post(
            "https://api.openai.com/v1/chat/completions",
            mapOf("Authorization" to "Bearer $key"),
            body,
            "ChatGPT",
        )
        return json.getJSONArray("choices").getJSONObject(0)
            .getJSONObject("message").optString("content")
    }

    private fun post(url: String, headers: Map<String, String>, body: JSONObject, name: String): JSONObject {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val apiMsg = runCatching { JSONObject(text).getJSONObject("error").getString("message") }
                    .getOrDefault("HTTP $code")
                val friendly = when (code) {
                    400 -> if (apiMsg.contains("API key", ignoreCase = true)) "La clave API de $name no es válida." else "$name rechazó la petición: $apiMsg"
                    401, 403 -> "La clave API de $name no es válida o no tiene permisos."
                    404 -> "El modelo no existe o tu clave no tiene acceso a él: $apiMsg"
                    429 -> "Has superado el límite o la cuota de $name. Espera un poco o revisa tu saldo."
                    in 500..599 -> "$name está saturado o caído ahora mismo. Prueba otra vez."
                    else -> "$name respondió con un error ($code): $apiMsg"
                }
                throw GenerationException(friendly)
            }
            return JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }

    /* ------------------------------ Utilidades ------------------------------ */

    private fun parse(raw: String): List<String> =
        raw.lines()
            .map { line ->
                line.trim()
                    .replace(Regex("^[\\-*•\\d.)\\s]+"), "")
                    .trim(' ', '*', '"', '\'', '.', ',', ';', ':', '¡', '!', '¿', '?')
                    .trim()
            }
            .filter { it.isNotEmpty() && it.length <= 30 && it.split(' ').size <= 3 && !it.contains(':') }
            .map { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
            .distinctBy { normalize(it) }

    fun normalize(s: String): String =
        java.text.Normalizer.normalize(s.lowercase().trim(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
}
