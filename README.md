<div align="center">

# ADB Link

<img src="docs/icons/adb-link.png" alt="Icono de ADB Link" width="112"/>

**ADB por Tailscale y un punto de actividad para Codex. Una sola app, dos indicadores independientes.**

[![Android 14+](https://img.shields.io/badge/Android-14%2B-00aaff)](docs/GUIA.md)
[![Preliminar](https://img.shields.io/badge/estado-beta-d820ff)](docs/VERIFICACION.md)
[![Apache 2.0](https://img.shields.io/badge/licencia-Apache%202.0-yellow)](LICENSE)

[Descargar APK](https://github.com/ByXuXy88/adb-link/releases) · [Configuración con imágenes](docs/CONFIGURACION.md) · [Guía paso a paso](docs/GUIA.md) · [Qué se ha probado](docs/VERIFICACION.md)

![Esquema técnico de conexión remota](docs/conexion.png)

</div>

ADB Link reúne el monitor **ADB** y **Estado de Codex**. El primero comprueba si el servicio local responde; el segundo muestra si el asistente trabaja en segundo plano, usa la pantalla o espera una respuesta. No activa ADB, no sustituye Tailscale ni concede acceso remoto por sí sola.

Este proyecto es independiente de MorpheFlow. No parchea aplicaciones ni configura repositorios de automatización.

## Cómo dejarlo configurado

[![Valores de configuración por aplicación](docs/configuracion.png)](docs/CONFIGURACION.md)

[Ver cada ajuste, su ubicación y la comprobación final →](docs/CONFIGURACION.md)

## Qué necesitas

| Componente | Para qué sirve |
|---|---|
| [Android Platform Tools / ADB](https://developer.android.com/tools/adb) | Instalar aplicaciones, ejecutar comandos y hacer pruebas con autorización del propietario. |
| <img src="docs/icons/tailscale.png" width="28" alt=""/> [Tailscale](https://tailscale.com/download) en móvil y PC | Comunicar tus dispositivos mediante una red privada, también con datos móviles. |
| <img src="docs/icons/shizuku-plus.png" width="28" alt=""/> [Shizuku+](https://github.com/thejaustin/ShizukuPlus) | En el dispositivo probado, prepara y recupera ADB TCP a través de una Wi-Fi de confianza. Su comportamiento depende de Android y de su configuración. |
| <img src="docs/icons/adb-link.png" width="28" alt=""/> **ADB Link**, Android 14 o superior | Consultar ADB y mostrar el punto de actividad. |
| [scrcpy](https://github.com/Genymobile/scrcpy), opcional | Control visual sobre una conexión ADB ya operativa. |

**No hace falta mantener la Wi-Fi conectada durante toda la sesión.** Primero debe existir un ADB TCP autorizado y operativo. Tras un reinicio en frío, Tailscale por sí solo no lo recuperó en el teléfono probado: hizo falta volver brevemente a la Wi-Fi de confianza. No prometemos arranque en frío solo con datos ni compatibilidad automática con cualquier fabricante.

## Los dos indicadores

| Indicador | Qué significa | Qué no demuestra |
|---|---|---|
| Aviso «ADB» o resultado de la comprobación en la app | El monitor recibe un paquete válido de ADB en `127.0.0.1:5555`. | Que un PC esté conectado. Su ausencia tampoco garantiza que ADB esté apagado: el monitor puede estar detenido. |
| 🔵 Azul | Trabajo en segundo plano. | Que se esté usando la pantalla. |
| 🟣 Morado | Uso de la pantalla: abrir apps, tocar o desplazar. | Que la app pueda desbloquear el teléfono. |
| 🟡 Amarillo | Hace falta una respuesta del propietario. | El contenido de la pregunta: consúltalo en el chat. |
| 🔴 Rojo | Parado, terminado o sin señal reciente. | La causa exacta de la parada o si se agotó una cuota. |

Como los dos servicios pertenecen ahora a una sola app, la entrada «ADB Link» en «Aplicaciones activas» puede aparecer por cualquiera de ellos. Esa entrada, por sí sola, no confirma que ADB responda: consulta el aviso «ADB» o abre la comprobación de la app.

Los canales son silenciosos. Puedes ocultar sus notificaciones sin que la app vuelva a pedir permiso ni cree canales alternativos. Ocultar el punto no detiene ADB, Shizuku+, Tailscale ni el trabajo del PC.

## Empezar

1. Instala el APK de [Releases](https://github.com/ByXuXy88/adb-link/releases). Abre **ADB Link** y pulsa **Activar monitor y comprobar**.
2. Prepara la conexión siguiendo la [guía](docs/GUIA.md). Tailscale y ADB son configuraciones distintas.
3. Si quieres el punto, autoriza la superposición. La accesibilidad es opcional, de activación manual, y solo dibuja el punto también en el bloqueo; no solicita contenido de ventanas, eventos, gestos, capturas ni teclas.
4. Configura el [relé del PC](docs/GUIA.md#punto-de-codex-opcional). El APK solo no sabe lo que hace Codex.

**Detener ADB Link desde Android detiene los indicadores de esta app; no apaga el servicio ADB de Android.** No es un interruptor de seguridad. No abras puertos del router ni desactives la autenticación ADB. El listener TCP de Android puede escuchar en otras interfaces además de Tailscale; revisa [Seguridad](docs/GUIA.md#seguridad-y-límites).

## Compilar

Necesitas Python 3.10+, JDK 17+ (probado con 21), Android SDK 36 y Build Tools 36.0.0. No hay dependencias de terceros dentro del APK.

```powershell
$env:ANDROID_HOME = 'C:\Android\sdk'
$env:JAVA_HOME = 'C:\Java\jdk-21'
python build.py
```

Genera `build/aligned.apk`, sin firmar. Para firmar con tu propia identidad, guarda el almacén fuera del repositorio y suministra la contraseña mediante una variable de entorno local:

```powershell
python build.py --keystore C:\Privado\release.p12 --alias release --password-env ADB_LINK_SIGNING_PASSWORD
python -m unittest discover -s pc -p test_status.py
```

El identificador `org.codex.workstatus` se conserva para poder actualizar la antigua utilidad Estado de Codex sin perder sus preferencias ni su componente de accesibilidad. No indica afiliación con OpenAI.

## Créditos

Gracias a **RikkaApps**, **thejaustin** y los colaboradores de **Shizuku / Shizuku+**, al equipo de **Tailscale**, a **Android Open Source Project** y a **Genymobile / scrcpy**. Este proyecto reúne indicadores y documenta un flujo autorizado sobre su trabajo; cada herramienta sigue perteneciendo a sus autores. No distribuimos ni modificamos sus aplicaciones. El icono de depuración ADB procede de AOSP y conserva su aviso Apache 2.0. Véase [NOTICE](NOTICE).

La conexión, el arranque automático y los permisos dependen del sistema. Consulta las [pruebas y limitaciones](docs/VERIFICACION.md) antes de utilizarlo en otro teléfono.
