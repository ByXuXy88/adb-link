# Privacidad

ADB Link muestra una respuesta del protocolo ADB local y estados enviados desde un PC autorizado.

- El monitor consulta `127.0.0.1:5555` sin enviar claves ni comandos de control.
- Los componentes de estados requieren el permiso de sistema `DUMP`; una aplicación ordinaria no puede controlarlos.
- No utiliza cámara o micrófono, no captura pantalla y no lee mensajes, ventanas o gestos.
- La accesibilidad opcional solo dibuja; no solicita contenido de ventanas, eventos, capturas o entrada.
- No contiene publicidad, analítica, telemetría ni un backend de cuentas.
- Las preferencias permanecen en almacenamiento privado; la copia de seguridad automática está desactivada.

El relé observa discriminadores de ciclo de vida de un único archivo local de sesión. No copia mensajes ni argumentos. Guarda configuración y metadatos de salud locales; revísalos antes de adjuntarlos a un informe. El formato puede cambiar y no es una API oficial.

Tailscale, Shizuku+, Android, Codex y otras herramientas tienen sus propios permisos y políticas. Esta declaración no describe su comportamiento.

Las capturas y el recorrido del repositorio proceden de un emulador. Las ilustraciones y el material oficial de terceros están identificados en [los créditos](docs/CREDITOS.md).
