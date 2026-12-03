# Preguntas frecuentes

[← Portada](../README.md) · [Primeros pasos](EMPEZAR.md) · [Guía técnica](GUIA.md)

## ¿Necesito mantener la Wi-Fi conectada?

Se verificó el uso por datos después de preparar ADB TCP y conectar Tailscale. Depende de que ADB siga activo. Tras reiniciar puede hacer falta volver a una Wi-Fi de confianza.

## ¿Tailscale conectado significa que ADB funciona?

No. Da conectividad, pero no inicia un servicio ADB detenido. Comprueba una respuesta real y la identidad del teléfono.

## ¿ADB Link configura las otras apps?

No. Se instalan y autorizan por separado. [La ficha visual](CONFIGURACION.md) indica los valores del método probado.

## ¿Tiene el mismo control que ADB por USB?

Utiliza los permisos shell normales de ADB para instalaciones, archivos accesibles, registros y pruebas. No concede root, acceso a datos privados de otras apps, desbloqueo, Fastboot o recuperación.

## ¿Qué diferencia hay entre el aviso ADB y el punto?

El aviso sigue una comprobación local del protocolo; el punto recibe estados del PC. La entrada ADB Link de «Aplicaciones activas» puede estar presente por cualquiera de los servicios y no demuestra por sí sola que ADB responda.

## ¿Detener apaga ADB?

Detener ADB Link para sus indicadores; no apaga Android ADB. Ocultarlos o desconectar Tailscale tampoco garantiza que Android haya dejado de escuchar en otras interfaces.

## ¿Puedo ocultar las notificaciones?

Sí. Los canales son silenciosos y se respeta su ocultación, sin pedir el permiso otra vez al abrir ni crear canales alternativos. El punto puede funcionar con las notificaciones ocultas.

## ¿Por qué no veo el punto en una pantalla?

Revisa el relé, el chat seleccionado, los permisos y una posible ocultación manual. La accesibilidad voluntaria dibuja también en el bloqueo y algunas apps que ocultan la superposición normal. No se garantiza visibilidad universal.

## ¿Rojo significa que se agotó Codex?

Puede ser fin, interrupción o pérdida de señal. No distingue siempre la causa exacta. Consulta el chat y la salud del relé.

## ¿Debo desactivar mi DNS o mi otra VPN?

En el equipo probado se conservó el DNS privado y se desactivó usar el DNS de Tailscale. Revisa cada conexión si falla. Otra VPN de Android puede reemplazar a Tailscale; verifica que siga conectado antes de trabajar.

## ¿Cuánta batería consume?

No se ha medido un porcentaje. El monitor no usa wake locks y consulta el protocolo cada 20 segundos mientras está activo. Android decide cuándo ejecuta los trabajos de recuperación. Pantalla, transferencias y otras herramientas también consumen batería.

## ¿Por qué Android rechaza la actualización?

Revisa versión, compatibilidad y firma. No desinstales una app con datos que quieras conservar sin revisar las consecuencias. [Firma y compilación](COMPILAR.md).

## ¿Dónde notifico un error?

Abre una [incidencia](https://github.com/ByXuXy88/adb-link/issues) con modelo, Android, versión y pasos mínimos. No publiques cuentas, IPs personales, claves, códigos o conversaciones. Para vulnerabilidades, consulta [Seguridad](../SECURITY.md).
