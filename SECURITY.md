# Seguridad y límites

El proyecto está en fase preliminar. Las correcciones se publicarán para la versión vigente; no se ha comprometido mantenimiento de ramas antiguas.

## Informar de una vulnerabilidad

Si GitHub muestra **Security → Report a vulnerability**, utiliza ese canal privado. Si no está disponible, abre una incidencia solicitando un medio privado, sin publicar la vulnerabilidad ni datos de acceso. No hay un correo de seguridad dedicado ni un plazo de respuesta garantizado.

## Alcance

- Tailscale protege el trayecto privado, pero no restringe por sí solo la escucha ADB a su interfaz.
- Android ADB TCP puede escuchar en otras interfaces. No abras 5555 en el router ni desactives la autenticación. Limita los dispositivos y reglas de tu red privada.
- Detener, ocultar o desinstalar ADB Link no apaga ADB; desconectar Tailscale tampoco confirma su apagado en otras redes.
- No se ha demostrado un apagado sostenido con un botón que conviva con la recuperación automática de Shizuku+. La app no promete ese efecto.
- Tailscale no inicia un ADB detenido tras reiniciar. Verifica protocolo e identidad.
- ADB no concede root ni supera el bloqueo; no proporciona Fastboot o recuperación.

La app no guarda claves privadas ADB. Sus componentes de estados requieren `DUMP`; la accesibilidad gráfica no solicita lectura, eventos, gestos o capturas. [Pruebas y alcance](docs/VERIFICACION.md) · [Guía de seguridad](docs/GUIA.md#seguridad-y-límites) · [Privacidad](PRIVACY.md).
