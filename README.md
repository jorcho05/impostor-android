<div align="center">

<img src="docs/icon.png" width="110" alt="Icono de Impostor" />

# Impostor

**El juego del impostor para jugar en grupo con un solo móvil.**
Una IA inventa la palabra secreta y la app reparte los papeles al azar.

[![Descargar APK](https://img.shields.io/badge/Descargar-APK-8B6CFF?style=for-the-badge&logo=android&logoColor=white)](../../releases/latest)

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![IA](https://img.shields.io/badge/IA-Gemini%20%C2%B7%20Claude%20%C2%B7%20ChatGPT-E5484D)
![Licencia MIT](https://img.shields.io/badge/licencia-MIT-blue)

</div>

---

## Índice

- [¿Qué es?](#qué-es)
- [Capturas](#capturas)
- [Cómo se juega](#cómo-se-juega)
- [Características](#características)
- [Instalación](#instalación)
- [Configurar la IA](#configurar-la-ia)
- [Cómo funciona por dentro](#cómo-funciona-por-dentro)
- [Privacidad y seguridad](#privacidad-y-seguridad)
- [Compilar desde el código](#compilar-desde-el-código)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Personalizar](#personalizar)
- [Solución de problemas](#solución-de-problemas)
- [Licencia](#licencia)

---

## ¿Qué es?

**Impostor** es una app Android para jugar en persona al juego del impostor. Todos los jugadores reciben la **misma palabra secreta**, menos **el impostor (o los impostores, tú eliges cuántos)**, a quienes solo les sale que lo son.

Por turnos, cada uno dice algo relacionado con la palabra, sin ponérselo fácil al impostor. El impostor tiene que disimular y descubrir de qué se habla. Al final se vota para pillarlo.

La app hace solo lo que hace falta y nada más: **no hay rondas, ni puntos, ni cuentas.** Metes los nombres, os pasáis el móvil y a jugar.

## Capturas

<div align="center">

| Jugadores | Tarjeta oculta | Palabra | Impostor |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/jugadores.png" width="190" alt="Menú de jugadores" /> | <img src="docs/screenshots/tarjeta.png" width="190" alt="Tarjeta boca abajo" /> | <img src="docs/screenshots/palabra.png" width="190" alt="Tarjeta con la palabra" /> | <img src="docs/screenshots/impostor.png" width="190" alt="Tarjeta del impostor" /> |

| Quién empieza | Resultado | Ajustes de IA |
|:---:|:---:|:---:|
| <img src="docs/screenshots/empieza.png" width="190" alt="Pantalla de quién empieza" /> | <img src="docs/screenshots/resultado.png" width="190" alt="Palabra e impostor revelados" /> | <img src="docs/screenshots/ajustes.png" width="190" alt="Ajustes de IA" /> |

</div>

## Cómo se juega

1. **Añade a los jugadores** en el menú principal (mínimo 3). La lista se guarda para la próxima partida.
2. **Elige cuántos impostores** habrá con las flechas. El máximo depende de los jugadores: siempre quedan al menos dos con la palabra. También se guarda.
3. Pulsa **Empezar**. La IA genera una palabra en un par de segundos.
4. Aparece **"Turno de [nombre]"**. Esa persona **mantiene pulsada la tarjeta**: se da la vuelta y muestra la palabra (en verde) o **ERES EL IMPOSTOR** (en rojo). Si hay varios, la tarjeta dice cuántos sois, pero no quiénes son los demás. Al soltar, vuelve a quedar boca abajo.
5. Pulsa **Pasar a [siguiente]** y dale el móvil a esa persona. El botón no se activa hasta que el jugador ha mirado su tarjeta, así nadie se queda sin verla.
6. Cuando la ha visto el último, pulsa **Empezar**. La app dice **quién empieza a hablar**, elegido al azar (puede tocarle al impostor).
7. Jugad: cada uno dice una palabra o pista y después votáis.
8. Al terminar:
   - **Mostrar palabra** enseña la palabra y quiénes eran los impostores.
   - **Volver a empezar** genera otra palabra con los mismos jugadores y reparte los papeles de nuevo.

> **¿No os gusta la palabra?** Mientras os pasáis el móvil siempre tenéis arriba el botón **Otra palabra**, que la descarta y genera una nueva desde el primer jugador.

## Características

| | |
|---|---|
| **Varios impostores** | Elige cuántos antes de cada partida, desde 1 hasta el número de jugadores menos 2. |
| **Palabras ilimitadas** | Las genera una IA en cada partida. No hay una lista fija que acabéis aprendiéndoos. |
| **Sin nombres propios** | Ni personas, ni actores, ni películas, ni marcas. Solo palabras comunes: alimentos, animales, objetos, lugares, profesiones, deportes… |
| **56 categorías** | La app elige una categoría al azar en cada partida para que las palabras sean variadas. |
| **Sin repeticiones** | Recuerda las últimas 60 palabras y no las repite. |
| **Azar real** | Impostores, quién empieza y palabra final se eligen con `SecureRandom` en el propio móvil, no los decide la IA. |
| **3 proveedores de IA** | Gemini, Claude o ChatGPT, con tu propia clave API. |
| **Diseño Liquid Glass** | Paneles de cristal translúcido sobre un fondo de luces en movimiento. |
| **Tarjeta con giro 3D** | Animación de volteo y vibración al pulsar. |
| **Ligera** | APK de ~1 MB, sin anuncios, sin cuentas, sin rastreadores. |

## Instalación

### Opción A: descargar el APK (recomendado)

1. Descarga `Impostor.apk` desde la [última versión](../../releases/latest).
2. Ábrelo en el móvil. Android te pedirá permiso para **instalar apps de origen desconocido**: acéptalo para tu navegador o gestor de archivos.
3. Abre **Impostor**, toca el ⚙️ y [configura tu clave API](#configurar-la-ia).

**Requisitos:** Android 8.0 o superior y conexión a internet.

### Opción B: compilarlo tú

Mira [Compilar desde el código](#compilar-desde-el-código).

## Configurar la IA

La app **no trae ninguna clave incluida**: cada uno usa la suya. Toca el **⚙️** del menú principal (o el aviso amarillo que aparece si aún no hay clave):

1. Elige el **proveedor**: Gemini, Claude o ChatGPT.
2. Pega tu **clave API**.
3. Si quieres, cambia el **modelo**. Si lo dejas vacío se usa el recomendado.
4. Pulsa **Probar conexión**. Si todo va bien verás una palabra de prueba en verde.

Puedes guardar una clave por proveedor y cambiar de uno a otro cuando quieras. Si pegas una clave que parece de otro proveedor (por ejemplo, una `sk-ant-…` estando en ChatGPT), la app te avisa y te ofrece cambiarlo.

| Proveedor | Dónde conseguir la clave | Empieza por | Modelo por defecto |
|---|---|---|---|
| **Gemini** (Google) | [aistudio.google.com/apikey](https://aistudio.google.com/apikey) | `AIza…` | `gemini-flash-lite-latest` |
| **Claude** (Anthropic) | [console.anthropic.com/settings/keys](https://console.anthropic.com/settings/keys) | `sk-ant-…` | `claude-haiku-5-5` |
| **ChatGPT** (OpenAI) | [platform.openai.com/api-keys](https://platform.openai.com/api-keys) | `sk-…` | `gpt-5-mini` |

> **¿Cuál elijo?** Para este juego cualquiera sirve, porque solo se piden 20 palabras por partida y es un gasto mínimo. **Gemini** suele ser la opción más cómoda para empezar porque Google ofrece un nivel gratuito. En Claude y ChatGPT la API se paga aparte de la suscripción de la web (Claude Pro / ChatGPT Plus no incluyen uso de API).

<details>
<summary><b>Detalles técnicos de cada proveedor</b></summary>

| Proveedor | Endpoint | Autenticación |
|---|---|---|
| Gemini | `POST generativelanguage.googleapis.com/v1beta/models/{modelo}:generateContent` | cabecera `x-goog-api-key` |
| Claude | `POST api.anthropic.com/v1/messages` | cabeceras `x-api-key` + `anthropic-version: 2023-06-01` |
| ChatGPT | `POST api.openai.com/v1/chat/completions` | cabecera `Authorization: Bearer …` |

- **Gemini:** si no fijas un modelo, la app prueba en orden `gemini-flash-lite-latest` → `gemini-3.5-flash-lite` → `gemini-flash-latest`, por si alguno está saturado.
- **ChatGPT:** con modelos de razonamiento (`gpt-5*`, `o*`) se envía `reasoning_effort: "low"` para que la respuesta sea rápida.
- Todas las llamadas usan `HttpURLConnection` y `org.json` de Android, sin librerías de red externas.

</details>

## Cómo funciona por dentro

La IA **solo propone palabras**. Todo lo que tiene que ser justo lo decide la app:

```mermaid
flowchart LR
    A[Empezar] --> B["La app elige<br/>una categoría al azar"]
    B --> C["La IA propone<br/>20 palabras"]
    C --> D["La app descarta<br/>las usadas hace poco"]
    D --> E["La app elige al azar:<br/>palabra · impostor · quién empieza"]
    E --> F[Tarjetas]
    F --> G["Empieza: …"]
```

- Pedir **20 candidatas** y que elija la app evita que la IA repita siempre las mismas palabras. Los modelos tienden a responder "elefante" una y otra vez.
- El prompt prohíbe expresamente nombres propios, personas, personajes, películas, series, libros, canciones, marcas, equipos, ciudades y países.
- La respuesta se limpia: se quitan viñetas y numeración, y se descartan líneas de más de 3 palabras y duplicados (sin tener en cuenta las tildes).

## Privacidad y seguridad

- 🔑 **Tu clave se queda en tu móvil**, en el almacenamiento privado de la app y fuera de las copias de seguridad de Android, y solo se envía al proveedor que hayas elegido.
- 🚫 **El repositorio y el APK publicado no contienen ninguna clave.**
- 📵 **Sin analíticas, anuncios ni cuentas.** El único permiso que pide la app es `INTERNET`.
- 📤 Al proveedor de IA solo le llega el texto de la petición (categoría y palabras a evitar). **Nunca los nombres de los jugadores.**

> **Consejo:** pon un límite de gasto en el panel de tu proveedor y, si alguna vez compartes una clave sin querer, revócala y crea otra.

## Compilar desde el código

**Requisitos:** JDK 17 o superior (el de Android Studio sirve) y Android SDK con la plataforma 35.

```bash
git clone https://github.com/jorcho05/impostor-android.git
cd impostor-android

# Indica dónde está tu Android SDK (Android Studio lo hace solo)
echo "sdk.dir=/ruta/a/Android/Sdk" > local.properties

# APK de release (optimizado con R8)
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

En Windows usa `gradlew.bat assembleRelease`. También puedes abrir la carpeta con **Android Studio** y darle a ▶️.

> El build de release se firma con la clave de depuración para poder instalarlo directamente. Si vas a distribuirlo en serio, crea tu propio keystore y configúralo en `app/build.gradle.kts`. Un APK firmado con otra clave no se instala encima de este: habría que desinstalar el anterior primero.

**Stack:** Kotlin 2.0 · Jetpack Compose (Material 3) · AGP 8.7 · Gradle 8.11 · `minSdk 26` · `targetSdk 35`

## Estructura del proyecto

```
app/src/main/java/com/impostor/app/
├── MainActivity.kt     # Pantallas (Compose): jugadores, tarjetas, final y ajustes
├── Glass.kt            # Estilo Liquid Glass: colores, fondo animado, paneles y botones
├── GameViewModel.kt    # Estado del juego y sorteo de impostores y de quién empieza
├── WordGenerator.kt    # Prompt, llamadas a Gemini, Claude y OpenAI, y limpieza de la respuesta
└── AiSettings.kt       # Proveedores, modelos por defecto y guardado de claves
```

## Personalizar

| Quiero… | Dónde |
|---|---|
| Añadir o quitar **categorías** | Lista `categories` en [`WordGenerator.kt`](app/src/main/java/com/impostor/app/WordGenerator.kt) |
| Cambiar las **reglas del prompt** | Función `buildPrompt` en [`WordGenerator.kt`](app/src/main/java/com/impostor/app/WordGenerator.kt) |
| Cambiar los **modelos por defecto** | Enum `Provider` en [`AiSettings.kt`](app/src/main/java/com/impostor/app/AiSettings.kt) |
| Cambiar **cuántas palabras se recuerdan** | Función `rememberWord` en [`GameViewModel.kt`](app/src/main/java/com/impostor/app/GameViewModel.kt) (60 por defecto) |
| Cambiar los **colores** | Constantes al principio de [`Glass.kt`](app/src/main/java/com/impostor/app/Glass.kt) |

## Solución de problemas

<details>
<summary><b>"La clave API no es válida"</b></summary>

Comprueba que el proveedor seleccionado coincide con la clave y que la has pegado entera, sin espacios. Con *Ver* puedes revisarla. En Gemini, asegúrate de que la clave tiene activada la *Generative Language API*.
</details>

<details>
<summary><b>"El modelo no existe o tu clave no tiene acceso a él"</b></summary>

Los proveedores retiran modelos con el tiempo. Deja el campo **Modelo** vacío para usar el recomendado o escribe uno que aparezca en la documentación de tu proveedor.
</details>

<details>
<summary><b>"Has superado el límite o la cuota"</b></summary>

Has alcanzado el límite del nivel gratuito o te has quedado sin saldo. Espera un poco, revisa la facturación en el panel del proveedor o cambia a otro proveedor desde ⚙️.
</details>

<details>
<summary><b>"Sin conexión a internet o la IA no responde"</b></summary>

La app necesita internet para generar cada palabra. Comprueba la conexión y pulsa *Reintentar*.
</details>

<details>
<summary><b>Android no me deja instalar el APK</b></summary>

Activa *Instalar apps desconocidas* para la app con la que abres el archivo (Chrome, Archivos…) en *Ajustes → Aplicaciones → Acceso especial*. Si ya tenías una versión firmada con otra clave, desinstálala primero.
</details>

## Licencia

Distribuido bajo la licencia **MIT**. Consulta [`LICENSE`](LICENSE).

<div align="center">
<sub>Hecho para jugar con amigos 🕵️</sub>
</div>
