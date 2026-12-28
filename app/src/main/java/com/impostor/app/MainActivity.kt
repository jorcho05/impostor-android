package com.impostor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Bg = Color(0xFF12101A)
private val Surface = Color(0xFF1E1A2B)
private val Accent = Color(0xFF8B6CFF)
private val Red = Color(0xFFE5484D)
private val Green = Color(0xFF2FBF71)
private val Muted = Color(0xFFA8A3B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    onPrimary = Color.White,
                    background = Bg,
                    surface = Surface,
                    error = Red,
                )
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Bg)
                        .safeDrawingPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    App()
                }
            }
        }
    }
}

@Composable
private fun App(vm: GameViewModel = viewModel()) {
    val screen = vm.screen
    when (screen) {
        Screen.Setup -> Unit
        Screen.Settings -> BackHandler { vm.closeSettings() }
        else -> BackHandler { vm.backToSetup() }
    }

    when (screen) {
        Screen.Setup -> SetupScreen(vm)
        Screen.Loading -> LoadingScreen(onCancel = vm::backToSetup)
        is Screen.Error -> ErrorScreen(
            screen.message, onRetry = vm::newRound, onBack = vm::backToSetup, onSettings = vm::openSettings,
        )
        Screen.Reveal -> RevealScreen(vm)
        Screen.Final -> FinalScreen(vm)
        Screen.Settings -> SettingsScreen(vm)
    }
}

/* ---------------------------- JUGADORES ---------------------------- */

@Composable
private fun SetupScreen(vm: GameViewModel) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun add() {
        if (name.isBlank()) return
        if (vm.addPlayer(name)) {
            name = ""; error = null
        } else error = "Ese nombre ya está en la lista"
    }

    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("IMPOSTOR", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                Text("Añade a los jugadores", color = Muted, fontSize = 16.sp)
            }
            IconButton(onClick = vm::openSettings, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = "Ajustes de IA", tint = Muted, modifier = Modifier.size(30.dp))
            }
        }
        if (!vm.aiReady) {
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF3A2A12))
                    .clickable(onClick = vm::openSettings)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFFB74D))
                Spacer(Modifier.width(10.dp))
                Text("Configura tu clave API de IA para poder jugar", color = Color(0xFFFFD699), modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Nombre") },
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { add() }),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.width(10.dp))
            FilledIconButton(
                onClick = { add() },
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Icon(Icons.Filled.Add, contentDescription = "Añadir") }
        }

        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(vm.players, key = { _, p -> p }) { i, p ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface)
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${i + 1}", color = Accent, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                    Text(p, color = Color.White, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.removePlayer(i) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Quitar", tint = Muted)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        if (vm.players.size < 3) {
            Text(
                "Mínimo 3 jugadores",
                color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
        BigButton("Empezar", enabled = vm.players.size >= 3, onClick = vm::newRound)
    }
}

/* ---------------------------- CARGA / ERROR ---------------------------- */

@Composable
private fun LoadingScreen(onCancel: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = Accent, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(20.dp))
        Text("Generando palabra…", color = Color.White, fontSize = 20.sp)
        Spacer(Modifier.height(32.dp))
        TextButton(onClick = onCancel) { Text("Cancelar", color = Muted) }
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit, onBack: () -> Unit, onSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("No se pudo generar la palabra", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(message, color = Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))
        BigButton("Reintentar", onClick = onRetry)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSettings) { Text("Ajustes de IA", color = Accent) }
        TextButton(onClick = onBack) { Text("Volver a jugadores", color = Muted) }
    }
}

/* ---------------------------- TARJETAS ---------------------------- */

@Composable
private fun RevealScreen(vm: GameViewModel) {
    val round = vm.round ?: return
    val i = vm.current
    val isLast = i == vm.players.lastIndex

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = vm::backToSetup) {
                Icon(Icons.Filled.Close, contentDescription = "Volver a jugadores", tint = Muted)
            }
            Text("${i + 1} / ${vm.players.size}", color = Muted, modifier = Modifier.weight(1f))
            TextButton(onClick = vm::newRound) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Otra palabra", color = Muted)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Turno de", color = Muted, fontSize = 18.sp)
        Text(
            vm.players[i], color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))

        // key: cada jugador tiene una tarjeta nueva, siempre boca abajo
        key(round, i) {
            var seen by remember { mutableStateOf(false) }
            var holding by remember { mutableStateOf(false) }

            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                FlipCard(
                    word = round.word,
                    isImpostor = i == round.impostor,
                    onHold = { h -> holding = h; if (h) seen = true },
                )
            }
            Spacer(Modifier.height(20.dp))
            BigButton(
                text = if (isLast) "Empezar" else "Pasar a ${vm.players[i + 1]}",
                enabled = seen && !holding,
                onClick = vm::next,
            )
            Text(
                if (seen) " " else "Mira tu tarjeta para continuar",
                color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun FlipCard(word: String, isImpostor: Boolean, onHold: (Boolean) -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (pressed) 180f else 0f, tween(320), label = "flip")
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(28.dp)

    Box(
        Modifier
            .fillMaxHeight()
            .aspectRatio(0.7f, matchHeightConstraintsFirst = true)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    onHold(true)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    try {
                        tryAwaitRelease()
                    } finally {
                        pressed = false
                        onHold(false)
                    }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        if (rotation <= 90f) {
            // Cara oculta
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(Color(0xFF3A2D7A), Color(0xFF1E1A2B))))
                    .border(2.dp, Accent.copy(alpha = 0.5f), shape),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("?", color = Color.White.copy(alpha = 0.9f), fontSize = 110.sp, fontWeight = FontWeight.Black)
                    Text("Mantén pulsado\npara ver", color = Muted, fontSize = 18.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            // Cara visible (girada para que no se lea al revés)
            val color = if (isImpostor) Red else Green
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(color.copy(alpha = 0.35f), Surface)))
                    .border(2.dp, color, shape)
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isImpostor) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ERES EL", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("IMPOSTOR", color = Red, fontSize = 40.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("La palabra es", color = Muted, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(word, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, lineHeight = 42.sp)
                    }
                }
            }
        }
    }
}

/* ---------------------------- FINAL ---------------------------- */

@Composable
private fun FinalScreen(vm: GameViewModel) {
    val round = vm.round ?: return

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth()) {
            IconButton(onClick = vm::backToSetup) {
                Icon(Icons.Filled.Close, contentDescription = "Volver a jugadores", tint = Muted)
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Empieza", color = Muted, fontSize = 22.sp)
            Text(
                vm.players[round.starter], color = Color.White, fontSize = 48.sp,
                fontWeight = FontWeight.Black, textAlign = TextAlign.Center, lineHeight = 52.sp,
            )

            if (vm.wordShown) {
                Spacer(Modifier.height(36.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Surface)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("La palabra era", color = Muted, fontSize = 16.sp)
                    Text(round.word, color = Green, fontSize = 34.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Text("El impostor era", color = Muted, fontSize = 16.sp)
                    Text(vm.players[round.impostor], color = Red, fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                }
            }
        }

        if (!vm.wordShown) {
            OutlinedButton(
                onClick = vm::showWord,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Mostrar palabra", fontSize = 18.sp, color = Color.White) }
            Spacer(Modifier.height(10.dp))
        }
        BigButton("Volver a empezar", onClick = vm::newRound)
    }
}

/* ---------------------------- AJUSTES DE IA ---------------------------- */

private fun guessProvider(key: String): Provider? = when {
    key.startsWith(Provider.GEMINI.keyPrefix) -> Provider.GEMINI
    key.startsWith(Provider.CLAUDE.keyPrefix) -> Provider.CLAUDE
    key.startsWith(Provider.OPENAI.keyPrefix) -> Provider.OPENAI
    else -> null
}

@Composable
private fun SettingsScreen(vm: GameViewModel) {
    var provider by remember { mutableStateOf(vm.ai.provider()) }
    var key by remember(provider) { mutableStateOf(vm.ai.key(provider)) }
    var model by remember(provider) { mutableStateOf(vm.ai.model(provider)) }
    var showKey by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(14.dp)

    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = vm::closeSettings) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
            Text("Ajustes de IA", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp)
        ) {
            Label("Proveedor")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Provider.entries.forEach { p ->
                    val selected = p == provider
                    Box(
                        Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(fieldShape)
                            .background(if (selected) Accent else Surface)
                            .border(1.dp, if (selected) Accent else Color(0xFF3A3450), fieldShape)
                            .clickable {
                                provider = p
                                vm.selectProvider(p)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            p.label, color = if (selected) Color.White else Muted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 16.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Label("Clave API de ${provider.label}")
            OutlinedTextField(
                value = key,
                onValueChange = { key = it.trim(); vm.saveAi(provider, key, model) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("${provider.keyPrefix}…") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                trailingIcon = {
                    TextButton(onClick = { showKey = !showKey }) {
                        Text(if (showKey) "Ocultar" else "Ver", color = Muted)
                    }
                },
                shape = fieldShape,
            )
            Text("Consíguela en ${provider.keyUrl}", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))

            val guessed = guessProvider(key)
            if (guessed != null && guessed != provider) {
                Text(
                    "Esta clave parece de ${guessed.label}. Toca aquí para cambiar.",
                    color = Color(0xFFFFB74D), fontSize = 13.sp,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clickable {
                            val k = key
                            vm.saveAi(guessed, k, vm.ai.model(guessed))
                            provider = guessed
                        },
                )
            }

            Spacer(Modifier.height(24.dp))
            Label("Modelo (opcional)")
            OutlinedTextField(
                value = model,
                onValueChange = { model = it.trim(); vm.saveAi(provider, key, model) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(provider.defaultModel) },
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                shape = fieldShape,
            )
            Text(
                "Déjalo vacío para usar el recomendado (${provider.defaultModel}).",
                color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = { vm.testAi(provider, key, model) },
                enabled = key.isNotBlank() && vm.testState != TestState.Running,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Probar conexión", color = Color.White, fontSize = 16.sp) }

            Spacer(Modifier.height(12.dp))
            when (val t = vm.testState) {
                TestState.Idle -> Unit
                TestState.Running -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Probando…", color = Muted)
                }
                is TestState.Ok -> Text("Funciona. Palabra de prueba: ${t.word}", color = Green, fontWeight = FontWeight.Bold)
                is TestState.Failed -> Text(t.message, color = Red)
            }

            Spacer(Modifier.height(28.dp))
            Text(
                "La clave se guarda solo en este móvil y únicamente se envía al proveedor que elijas. " +
                    "La IA solo propone palabras: quién es el impostor y quién empieza lo decide la app al azar.",
                color = Muted, fontSize = 13.sp, lineHeight = 18.sp,
            )
        }

        Spacer(Modifier.height(12.dp))
        BigButton("Listo", onClick = vm::closeSettings)
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun BigButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(58.dp),
        shape = RoundedCornerShape(16.dp),
    ) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
}
