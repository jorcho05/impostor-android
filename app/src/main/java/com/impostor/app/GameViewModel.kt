package com.impostor.app

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.security.SecureRandom

sealed interface Screen {
    data object Setup : Screen
    data object Loading : Screen
    data class Error(val message: String) : Screen
    data object Reveal : Screen
    data object Final : Screen
    data object Settings : Screen
}

sealed interface TestState {
    data object Idle : TestState
    data object Running : TestState
    data class Ok(val word: String) : TestState
    data class Failed(val message: String) : TestState
}

data class Round(
    val word: String,
    val impostors: Set<Int>,   // elegidos al azar por la app
    val starter: Int,          // elegido al azar por la app (puede ser el impostor)
)

class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("impostor", Context.MODE_PRIVATE)
    private val random = SecureRandom()
    private var job: Job? = null

    val players = mutableStateListOf<String>().apply { addAll(loadList("players")) }
    private var wantedImpostors by mutableStateOf(prefs.getInt("impostors", 1))

    /** Siempre quedan al menos dos jugadores con la palabra. */
    val maxImpostors: Int get() = (players.size - 2).coerceAtLeast(1)

    /** Impostores de la próxima partida: lo elegido, ajustado a los jugadores que hay. */
    val impostorCount: Int get() = wantedImpostors.coerceIn(1, maxImpostors)

    private val recentWords = loadList("recent").toMutableList()
    val ai = AiSettingsStore(prefs)

    /** true si el proveedor elegido tiene clave guardada. */
    var aiReady by mutableStateOf(ai.config().apiKey.isNotBlank())
        private set
    var testState by mutableStateOf<TestState>(TestState.Idle)
        private set
    private var testJob: Job? = null

    var screen by mutableStateOf<Screen>(Screen.Setup)
        private set
    var round by mutableStateOf<Round?>(null)
        private set
    var current by mutableStateOf(0)
        private set
    var wordShown by mutableStateOf(false)
        private set

    /** Devuelve false si el nombre está vacío o repetido. */
    fun addPlayer(name: String): Boolean {
        val n = name.trim()
        if (n.isEmpty() || players.any { it.equals(n, ignoreCase = true) }) return false
        players.add(n)
        saveList("players", players)
        return true
    }

    fun removePlayer(index: Int) {
        if (index in players.indices) {
            players.removeAt(index)
            saveList("players", players)
        }
    }

    fun changeImpostors(count: Int) {
        wantedImpostors = count.coerceIn(1, maxImpostors)
        prefs.edit().putInt("impostors", wantedImpostors).apply()
    }

    /** Empezar, volver a empezar u "otra palabra": siempre genera una palabra nueva. */
    fun newRound() {
        if (players.size < 3) {
            screen = Screen.Setup
            return
        }
        if (!aiReady) {
            openSettings()
            return
        }
        job?.cancel()
        screen = Screen.Loading
        job = viewModelScope.launch {
            try {
                val word = WordGenerator.generate(ai.config(), recentWords.toList())
                rememberWord(word)
                round = Round(
                    word = word,
                    impostors = players.indices.shuffled(random).take(impostorCount).toSet(),
                    starter = random.nextInt(players.size),
                )
                current = 0
                wordShown = false
                screen = Screen.Reveal
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                screen = Screen.Error(e.message ?: "No se pudo generar la palabra.")
            }
        }
    }

    fun next() {
        if (current < players.size - 1) current++ else screen = Screen.Final
    }

    fun showWord() {
        wordShown = true
    }

    fun backToSetup() {
        job?.cancel()
        round = null
        screen = Screen.Setup
    }

    fun openSettings() {
        job?.cancel()
        testState = TestState.Idle
        screen = Screen.Settings
    }

    fun saveAi(provider: Provider, key: String, model: String) {
        ai.save(provider, key, model)
        aiReady = ai.config().apiKey.isNotBlank()
    }

    fun selectProvider(provider: Provider) {
        ai.setProvider(provider)
        aiReady = ai.config().apiKey.isNotBlank()
        testJob?.cancel()
        testState = TestState.Idle
    }

    /** Genera una palabra de prueba con la configuración indicada (sin gastar el historial). */
    fun testAi(provider: Provider, key: String, model: String) {
        saveAi(provider, key, model)
        testJob?.cancel()
        testState = TestState.Running
        testJob = viewModelScope.launch {
            testState = try {
                TestState.Ok(WordGenerator.generate(AiConfig(provider, key.trim(), model.trim()), emptyList()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TestState.Failed(e.message ?: "Error desconocido")
            }
        }
    }

    fun closeSettings() {
        testJob?.cancel()
        testState = TestState.Idle
        screen = Screen.Setup
    }

    private fun rememberWord(word: String) {
        recentWords.removeAll { WordGenerator.normalize(it) == WordGenerator.normalize(word) }
        recentWords.add(0, word)
        while (recentWords.size > 60) recentWords.removeAt(recentWords.lastIndex)
        saveList("recent", recentWords)
    }

    private fun loadList(key: String): List<String> = runCatching {
        val arr = JSONArray(prefs.getString(key, "[]"))
        List(arr.length()) { arr.getString(it) }
    }.getOrDefault(emptyList())

    private fun saveList(key: String, list: List<String>) {
        prefs.edit().putString(key, JSONArray(list).toString()).apply()
    }
}
