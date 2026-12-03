# Instalación y primeros pasos

[← Portada](../README.md) · [Configuración visual](CONFIGURACION.md) · [Preguntas frecuentes](PREGUNTAS.md)

## 1. Instala la app

Descarga **ADB-Link-0.1.0-beta.2.apk** de [Releases](https://github.com/ByXuXy88/adb-link/releases/tag/v0.1.0-beta.2). Necesitas Android 14 o posterior. Si Android lo pide, permite temporalmente instalar desde la aplicación que utilizaste para abrir el APK.

Una versión anterior con la misma firma se actualiza sin desinstalar. Una compilación de otra persona puede tener una firma diferente y Android no la aceptará como actualización.

## 2. Prepara tus dispositivos

Instala Tailscale en móvil y PC y conecta tus propios dispositivos a la misma red privada. Prepara y autoriza ADB mediante una Wi-Fi de confianza: [conexión inicial sin cable](GUIA.md#2-activar-adb-la-primera-vez-sin-cable). Si utilizas Shizuku+, revisa [sus ajustes y el significado de Modo TCP](CONFIGURACION.md#2-shizuku-preparar-y-mantener-adb-tcp).

## 3. Comprueba ADB

En ADB Link, pulsa **Activar monitor y comprobar**. El resultado esperado es **ADB responde en este móvil**. Eso confirma una respuesta local del protocolo, no un PC conectado. Desde el PC verifica también el número de serie del destino antes de trabajar.

## 4. Activa el punto si lo necesitas

Usa **Permitir superposición** para el punto sobre otras apps. **Ver también en el bloqueo** explica la activación manual de **Punto de Codex en el bloqueo** en Accesibilidad. Solo dibuja; no lee ventanas, eventos, mensajes, capturas ni gestos. Algunas pantallas protegidas pueden ocultarlo.

Configura el [relé del PC para el chat autorizado](GUIA.md#punto-de-codex-opcional). El APK por sí solo no sabe lo que hace Codex.

## 5. Comprueba los datos móviles

Con ADB y Tailscale operativos, apaga la Wi-Fi y realiza una nueva conexión ADB por Tailscale. Verifica una respuesta real. Si funciona, podrás continuar con datos mientras ADB permanezca activo. Después de reiniciar puede hacer falta volver a una Wi-Fi de confianza; Tailscale no inicia ADB por sí solo.

![Preparación, conexión privada y estado](conexion.png)

Acuerda cuándo se puede usar la pantalla: las tareas compatibles pueden continuar en segundo plano; abrir apps y hacer gestos comparte la pantalla del propietario. El bloqueo seguro debe desbloquearlo su dueño cuando una tarea concreta lo necesite.

[Resolver problemas](PREGUNTAS.md) · [Seguridad](../SECURITY.md)
