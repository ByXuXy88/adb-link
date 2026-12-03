# Conectar sin mantener un cable o una Wi-Fi

[Ver antes la configuración ilustrada de cada aplicación →](CONFIGURACION.md)

## 1. Preparar tus dispositivos

Instala [Platform Tools](https://developer.android.com/tools/releases/platform-tools) en el PC y [Tailscale](https://tailscale.com/download) en ambos dispositivos. Inicia sesión en tu propia red privada y verifica que móvil y PC están conectados. No compartas códigos de acceso, enlaces de autorización ni claves ADB en incidencias públicas.

Conserva tu DNS privado. Para esta conexión no necesitas un nodo de salida ni usar el DNS de Tailscale. Otra aplicación VPN puede reemplazar la VPN de Tailscale en Android.

## 2. Activar ADB la primera vez, sin cable

Android 11+ ofrece [emparejamiento inalámbrico oficial](https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi). En una Wi-Fi de confianza:

1. Activa Opciones de desarrollador → Depuración inalámbrica. Acepta únicamente la red de confianza.
2. Abre «Vincular dispositivo con código». En el PC ejecuta `adb pair DIRECCION:PUERTO_DE_VINCULACION` e introduce el código temporal cuando lo solicite. No lo escribas en un comando guardado.
3. Vuelve a la pantalla principal de Depuración inalámbrica. Ejecuta `adb connect DIRECCION:PUERTO_DE_CONEXION`. **Son dos puertos distintos** y pueden cambiar.
4. Ejecuta `adb -s DIRECCION:PUERTO_DE_CONEXION shell getprop ro.serialno` y comprueba que es tu teléfono.
5. Si tu Android permite TCP nativo autenticado, ejecuta `adb -s DIRECCION:PUERTO_DE_CONEXION tcpip 5555`.
6. Con ambos dispositivos conectados a Tailscale, ejecuta `adb connect IP_TAILSCALE_DEL_MOVIL:5555`. Comprueba de nuevo el número de serie con ese destino explícito.

La ruta oficial utiliza inicialmente una misma red Wi-Fi; el acceso por la dirección de Tailscale depende del dispositivo y de la escucha ADB. No des por válido un icono verde: exige una respuesta real y comprueba la identidad.

No ejecutes `adb tcpip` contra un dispositivo ambiguo ni desactives la autenticación. No necesitas permisos root, cambiar de ROM ni abrir puertos del router.

## 3. Recuperación con Shizuku+

En el teléfono probado (Nothing Phone (3), Android 17), Shizuku+ ya estaba configurado por su propietario para arrancar y utilizar modo TCP en el puerto 5555. Su opción de apagar automáticamente la depuración inalámbrica evitaba avisos de confianza en otras redes. Se mantuvo esa preferencia.

La prueba real fue: reinicio con Wi-Fi apagada → desbloqueo local → Tailscale por datos → ADB no respondía. Al activar **solo la Wi-Fi de casa**, sin abrir las utilidades, Shizuku+ recuperó TCP y el monitor volvió a aparecer al cabo de unos minutos. La depuración inalámbrica volvió a quedar apagada, pero ADB TCP siguió disponible.

Esto describe una configuración concreta, no una función universal de ADB Link. Descarga Shizuku+ desde [su repositorio](https://github.com/thejaustin/ShizukuPlus), lee sus instrucciones y comprueba en tu equipo el inicio automático, modo TCP y las opciones de apagado. Una red nueva puede pedir autorización; cinco minutos no son una garantía. ADB Link no configura ni inicia Shizuku+.

## 4. Uso diario con datos

Mientras el móvil no se haya reiniciado y ADB siga activo:

1. Enciende el PC y conecta Tailscale en los dos dispositivos.
2. Conecta ADB a la dirección Tailscale del móvil y puerto 5555.
3. Verifica el número de serie y una respuesta shell antes de trabajar.
4. Puedes apagar la Wi-Fi y continuar con datos. Haz una reconexión de prueba para confirmar que no dependías de la ruta anterior.

Los comandos ADB deben llevar siempre `-s DESTINO` para evitar actuar sobre otro teléfono o emulador. Para ver/controlar la pantalla puedes usar `scrcpy -s DESTINO`; necesita que Android permita esa operación y no supera el bloqueo seguro.

## Punto de Codex, opcional

En **ADB Link**, permite la superposición. Para apps que la ocultan y para el bloqueo, puedes activar manualmente «Punto de Codex en el bloqueo» en Accesibilidad. El servicio es únicamente gráfico. No se garantiza visibilidad en todas las pantallas protegidas del sistema.

El relé `pc/status.py` es para Windows con Python. Guarda solo configuración local y metadatos de estado. Primero configura el destino verificado:

```powershell
python pc/status.py configure --adb C:\platform-tools\adb.exe --endpoint IP_TAILSCALE_DEL_MOVIL:5555 --serial NUMERO_DE_SERIE
python pc/status.py start
python pc/status.py blue
python pc/status.py purple
python pc/status.py yellow
python pc/status.py blue
python pc/status.py red
python pc/status.py stop
```

Sustituye los marcadores por tus datos locales. `start` requiere que el proceso se ejecute en el chat actual con `CODEX_THREAD_ID` o `CODEX_SESSION_ID` y que exista su archivo local de sesión. El relé observa los discriminadores de ciclo de vida de **ese único chat**, no sus mensajes ni argumentos. No es una integración oficial ni una API estable de Codex. Si cambia el formato puede fallar; no promete reconocer el motivo exacto de una interrupción o cuota. `status` permite comprobar su salud.

Los cambios azul/morado/amarillo deben enviarse explícitamente: un evento de herramienta no demuestra que se esté usando la pantalla. Antes de tocar, morado; al volver a tareas compatibles con el uso del propietario, azul; antes de pedir respuesta, amarillo, que permanece hasta recibirla. Sin señal del PC, el móvil pasa a rojo alrededor de 100 segundos y se apaga unos 15 segundos después. Los tiempos pueden variar.

El relé no añade instrucciones automáticamente a otros chats. Solo debes iniciarlo para una tarea y un teléfono autorizados. No requiere instalar hooks ni modificar aprobaciones de Codex. Las órdenes al servicio están protegidas por el permiso de sistema `DUMP`; una app ordinaria no puede enviar estados al punto.

## Seguridad y límites

- Tailscale protege el trayecto privado, pero **no restringe por sí solo el listener nativo ADB a su interfaz**. Este puede escuchar también en otras redes. Mantén autenticación, dispositivos de confianza y reglas de acceso de tu tailnet que permitan solo el PC necesario hacia el móvil en TCP 5555.
- No expongas 5555 por Internet, ni abras el router, ni aceptes claves de PCs desconocidos. La cercanía física por sí sola no concede acceso ADB; también hacen falta alcance de red y autorización o una vulnerabilidad.
- Ocultar, detener o desinstalar los indicadores no detiene Android ADB. Tampoco desconectar Tailscale garantiza que ADB haya dejado de escuchar en otras interfaces. El apagado sostenido con las opciones automáticas de Shizuku+ no quedó demostrado; no ofrecemos un botón engañoso de «apagar ADB».
- ADB remoto conserva los permisos shell normales de ADB por USB. No proporciona root, acceso a datos privados de otras apps, desbloqueo, Fastboot o recuperación.
- El PC puede compilar, consultar paquetes y hacer muchas tareas con el móvil bloqueado. Abrir apps y probar gestos comparte la pantalla con su propietario; no hay dos sesiones gráficas independientes.
- No se ha medido un porcentaje de batería. El monitor no usa wake locks; comprueba el protocolo cada 20 segundos mientras está activo y usa trabajos de recuperación sujetos al planificador de Android.

## Problemas habituales

| Síntoma | Qué comprobar |
|---|---|
| Tailscale aparece conectado pero ADB no responde | Tras reiniciar puede faltar preparar ADB; conecta una Wi-Fi de confianza y revisa Shizuku+. Tailscale no inicia adbd. |
| Puerto de emparejamiento falla | No es el puerto principal de conexión. Vuelve a consultar la ventana actual; los puertos cambian. |
| ADB muestra `unauthorized` | Desbloquea localmente y revisa la autorización del PC. No compartas la clave privada. |
| No aparece el aviso ADB | Puede estar oculto/detenido el monitor, o no responder ADB local en 5555. Abre la app y pulsa comprobar. La ausencia no demuestra que ADB esté apagado. |
| El punto no aparece | Comprueba relé, sesión actual, permiso de superposición y la opción voluntaria de accesibilidad. Respeta una ocultación o parada manual. |
| Rojo sin explicación | Puede ser fin, interrupción o pérdida de señal. Consulta el chat; el color no distingue todas las causas. |
| DNS falla o otra VPN reemplaza Tailscale | Revisa esa conexión. No desactives permanentemente un DNS privado pagado para ocultar el problema. |

## Migrar desde los dos indicadores antiguos

El APK publicado actualiza Estado de Codex (`org.codex.workstatus`) con la misma identidad de firma. Conserva su canal silencioso, ocultación y componente de accesibilidad. Abre ADB Link y activa su monitor ADB. Comprueba que responde antes de quitar el antiguo `org.codex.adbstatus`. La actualización no importa automáticamente preferencias de otra app ni elimina esa app por su cuenta.

Si compilas con tu propia firma no puedes actualizar una instalación firmada por otra persona: Android lo rechazará. Desinstalar para cambiar de firma pierde preferencias y requiere volver a autorizar los permisos opcionales.
