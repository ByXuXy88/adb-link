<div align="center">

<img src="docs/images/adb-link-banner.svg" alt="ADB Link — Tu móvil a distancia. El estado a la vista." width="760"/>

### Tu móvil a distancia. El estado a la vista.

Una app Android para reunir el **monitor ADB** y el **punto de actividad de Codex**.

<p><img src="docs/images/android.svg" alt="Android 14 o posterior" height="28"/> <img src="docs/images/version.svg" alt="Beta 0.1.0 beta 2" height="28"/> <a href="LICENSE"><img src="docs/images/license.svg" alt="Licencia Apache 2.0" height="28"/></a></p>

[Descargar APK](https://github.com/ByXuXy88/adb-link/releases/tag/v0.1.0-beta.2) · [Cómo empezar](docs/EMPEZAR.md) · [Configuración visual](docs/CONFIGURACION.md) · [Preguntas frecuentes](docs/PREGUNTAS.md) · [Informar de un problema](https://github.com/ByXuXy88/adb-link/issues)

<a href="https://github.com/ByXuXy88/adb-link/releases/download/v0.1.0-beta.2/ADB-Link-0.1.0-beta.2.apk"><img src="docs/images/download.svg" alt="Descargar ADB Link beta 2 para Android" width="310"/></a>

**Prepara ADB. Conecta Tailscale. Continúa con datos móviles.**

</div>

## Qué hace ADB Link

Comprueba si el servicio ADB local responde y muestra la actividad de una sesión de trabajo mediante un punto pequeño. Reúne ambos indicadores en una sola app, con controles independientes y notificaciones silenciosas.

La conexión remota utiliza **ADB y Tailscale**. Shizuku+ puede ayudar a preparar y recuperar ADB TCP en la configuración descrita en la guía. ADB Link muestra el estado; no activa la depuración ni concede acceso al móvil por sí sola.

| Función | Para qué sirve |
|---|---|
| **Monitor ADB** | Comprueba el protocolo en `127.0.0.1:5555`, sin enviar claves ni comandos de control. |
| **Punto de actividad** | Distingue segundo plano, uso de pantalla, preguntas y fin o pérdida de señal. |
| **Visibilidad en el bloqueo** | Opción voluntaria que solo dibuja el punto, sin leer ventanas, eventos, capturas ni gestos. |
| **Controles independientes** | Puedes ocultar el aviso ADB o el punto sin apagar la conexión. |
| **Relé del PC** | Vincula los estados a un único chat autorizado; no es una integración oficial de Codex. |
| **Guía para repetir el método** | Explica los ajustes, el arranque, la recuperación y sus límites. |

## Dentro de la app

<div align="center">
<table>
<tr><th>Servicio ADB y actividad</th><th>Permisos, conexión y ayuda</th></tr>
<tr><td><img src="docs/images/app-adb.png" alt="Monitor ADB y leyenda de actividad en la app" width="260"/></td><td><img src="docs/images/app-conexion.png" alt="Controles del punto, conexión privada y acceso a la guía" width="260"/></td></tr>
</table>
</div>

Capturas reales de la beta 2 en un emulador Android 16, sin cuentas ni datos personales. Son dos posiciones de desplazamiento de la misma pantalla.

## Un recorrido de la app

<p align="center"><a href="https://github.com/ByXuXy88/adb-link/releases/download/v0.1.0-beta.2/recorrido-adb-link.mp4"><img src="docs/images/recorrido-preview.gif" alt="Vista previa del recorrido real de ADB Link" width="240"/></a></p>

<p align="center"><a href="https://github.com/ByXuXy88/adb-link/releases/download/v0.1.0-beta.2/recorrido-adb-link.mp4">Ver o descargar el recorrido · MP4 · 15 segundos aproximadamente · sin audio</a></p>

Grabado en un emulador con la app ya instalada. Muestra los controles y cambios de color enviados desde el PC; no demuestra la instalación, una conexión por datos del emulador ni la recuperación tras reiniciar un teléfono.

## Cómo funciona la conexión

<p align="center"><a href="docs/conexion.png"><img src="docs/conexion.png" alt="Preparar ADB, conectar móvil y PC mediante Tailscale y consultar el estado" width="950"/></a></p>

Primero preparas ADB en una Wi-Fi de confianza. Después, con Tailscale conectado en móvil y PC y ADB operativo, puedes continuar por datos móviles. Tras reiniciar puede hacer falta volver a esa Wi-Fi: **Tailscale no inicia un ADB apagado**.

[Abrir esquema en PNG](docs/conexion.png) · [Versión SVG](docs/conexion.svg) · [Conexión inicial y recuperación](docs/GUIA.md)

## Empieza por aquí

1. Instala **ADB-Link-0.1.0-beta.2.apk** desde [Releases](https://github.com/ByXuXy88/adb-link/releases/tag/v0.1.0-beta.2). Requiere **Android 14 o posterior**.
2. Prepara Tailscale y ADB siguiendo [instalación y primeros pasos](docs/EMPEZAR.md).
3. En ADB Link, pulsa **Activar monitor y comprobar**. Espera una respuesta real; una VPN conectada no basta.
4. Si quieres el punto, autoriza su superposición y configura el relé del PC. La opción de bloqueo se activa manualmente en Android.
5. Comprueba el teléfono por ADB antes de trabajar y acuerda cuándo se puede ocupar su pantalla.

## Así debe quedar configurado

<p align="center"><a href="docs/CONFIGURACION.md"><img src="docs/configuracion.png" alt="Ficha de valores de Tailscale, Shizuku+, Android y ADB Link" width="850"/></a></p>

La ficha es una ilustración de valores, no una captura de los ajustes del teléfono. [Ver rutas, controles y comprobación final por aplicación →](docs/CONFIGURACION.md)

## Herramientas que necesitas

| Herramienta | Función |
|---|---|
| <img src="docs/icons/tailscale.png" alt="" width="28"/> **[Tailscale](https://tailscale.com/download)** | Red privada entre tu móvil y tu PC. |
| **[Android Platform Tools / ADB](https://developer.android.com/tools/adb)** | Conexión de depuración autorizada y operaciones del PC. |
| <img src="docs/icons/shizuku-plus.png" alt="" width="28"/> **[Shizuku+](https://github.com/thejaustin/ShizukuPlus)** | Preparación y recuperación TCP en el método probado. |
| <img src="docs/icons/adb-link.png" alt="" width="28"/> **ADB Link** | Monitor del protocolo y punto de actividad. |
| **[scrcpy](https://github.com/Genymobile/scrcpy)**, opcional | Control visual sobre una conexión ADB operativa. |

Cada persona usa su propia red y autoriza sus dispositivos. Las aplicaciones externas se descargan de sus autores; no están incluidas en este APK.

## Qué indica cada color

| Estado | Significado |
|---|---|
| 🔵 **Azul** | Trabajando en segundo plano. |
| 🟣 **Morado** | Usando la pantalla: abrir apps, tocar o desplazar. |
| 🟡 **Amarillo** | Hace falta una respuesta del propietario. |
| 🔴 **Rojo** | Parado, terminado o sin señal reciente. No distingue por sí solo el motivo. |

El punto depende del relé del PC. El aviso **ADB** depende de una comprobación local del protocolo. La entrada **ADB Link** de «Aplicaciones activas» puede aparecer por cualquiera de los servicios y no confirma por sí sola que ADB responda.

## Estado de esta beta

El relé y el protocolo tienen 30 pruebas unitarias; la app integrada superó nueve comprobaciones en Android 16 emulado. La actualización en segundo plano sobre Android 17 físico conservó la autorización de accesibilidad y se verificaron ADB, el estado azul y los bytes del APK instalado.

La revisión visual del panel en el teléfono real y la repetición de su recuperación tras reiniciar con la app unificada siguen pendientes. Las pruebas anteriores de las utilidades separadas son antecedentes. [Pruebas, resultados y alcance](docs/VERIFICACION.md).

## Privacidad y control

**Ocultar o detener ADB Link no apaga Android ADB.** Tampoco desconectar Tailscale garantiza que el servicio haya dejado de escuchar en otras interfaces. No es un interruptor de seguridad.

La app no captura la pantalla, no utiliza cámara ni micrófono y no cambia tu DNS, Shizuku+ o VPN. Puedes silenciar u ocultar sus notificaciones. El servicio opcional de accesibilidad únicamente dibuja el punto.

[Privacidad](PRIVACY.md) · [Seguridad y límites](SECURITY.md) · [Problemas habituales](docs/PREGUNTAS.md)

## Desarrollo

Python 3.10+, JDK 17+ —probado con 21—, Android SDK 36 y Build Tools 36.0.0.

```powershell
python build.py --sdk C:\Android\sdk --jdk C:\Java\jdk-21
python -m unittest discover -s pc -p test_status.py
```

La compilación genera un APK sin firmar. Una identidad de firma distinta no puede actualizar sobre el APK publicado.

[Compilar y probar](docs/COMPILAR.md) · [Contribuir](CONTRIBUTING.md) · [Cambios](CHANGELOG.md)

## Proyectos que lo hacen posible

Gracias a **RikkaApps**, a **thejaustin** y los colaboradores de **[Shizuku / Shizuku+](https://github.com/thejaustin/ShizukuPlus)**; al equipo de **[Tailscale](https://github.com/tailscale/tailscale-android)**; a **[Android Open Source Project](https://source.android.com/)** y a **[Genymobile / scrcpy](https://github.com/Genymobile/scrcpy)**.

Cada herramienta conserva su autoría. El símbolo ADB procede de AOSP; los iconos y materiales de terceros conservan sus avisos. [Créditos y licencias](docs/CREDITOS.md) · [Apache 2.0](LICENSE) · [NOTICE](NOTICE).

Proyecto comunitario independiente, sin afiliación ni respaldo oficial de OpenAI o de los autores de las herramientas citadas.
