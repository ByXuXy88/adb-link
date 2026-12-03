# Configuración visual, aplicación por aplicación

[← Volver a ADB Link](../README.md) · [Conexión inicial detallada](GUIA.md) · [Pruebas realizadas](VERIFICACION.md)

![Ficha de configuración ilustrada de Tailscale, Shizuku+, Android y ADB Link](configuracion.png)

La ficha es una **ilustración de los valores**, no una captura de los ajustes del teléfono. Reproduce la configuración que funcionó en el equipo probado. Los nombres, las traducciones y los menús pueden variar según Android y la versión de cada app.

## 1. Tailscale: la red privada

<img src="icons/tailscale.png" alt="Icono oficial de Tailscale" width="64"/>

Instala [Tailscale en móvil y PC](https://tailscale.com/download) e incorpora ambos a tu misma red privada. Para una configuración personal sencilla, utiliza tu propia cuenta en ambos.

| Dónde mirar | Cómo dejarlo para este método |
|---|---|
| Pantalla principal de móvil y PC | **Connected / Conectado** durante la sesión. |
| **Exit Node / Nodo de salida** | **None / Ninguno**. No hace falta enrutar toda tu navegación por otro dispositivo. |
| Menú de cuenta o ajustes → **DNS Settings / Ajustes de DNS** | **Use Tailscale DNS / Usar DNS de Tailscale: desactivado** para conservar el DNS privado usado en esta configuración. |
| Android → ajustes de VPN → Tailscale | **VPN siempre activa: desactivada** y **bloquear conexiones sin VPN: desactivado**, para utilizarlo bajo demanda. |
| Android → aplicaciones → Tailscale → batería | Permitir actividad en segundo plano si el sistema corta la conexión. En el teléfono probado estaba excluido de la optimización. |

Tu DNS privado de Android conserva el proveedor que tú elegiste. No copies el nombre de servidor de otra persona ni publiques el tuyo. Otra VPN puede reemplazar a Tailscale; comprueba que siga conectado antes de una sesión.

<details>
<summary>Ver la pantalla de ejemplo publicada por Tailscale</summary>

<img src="tailscale-public-screen.png" alt="Imagen promocional oficial del cliente Android de Tailscale, con datos de demostración del desarrollador" width="300"/>

Imagen del [repositorio oficial del cliente Android](https://github.com/tailscale/tailscale-android/blob/main/metadata/en-US/images/phoneScreenshots/1.png). Es una demostración del desarrollador, no una captura del móvil del propietario ni una prueba de nuestra configuración. Los nombres y direcciones que contiene pertenecen a ese material de ejemplo.

</details>

Referencias: [preferencias del cliente](https://tailscale.com/docs/features/client/manage-preferences), [nodos de salida](https://tailscale.com/docs/features/exit-nodes). Los ajustes anteriores describen nuestro método; no son requisitos universales para todos los usos de Tailscale.

## 2. Shizuku+: preparar y mantener ADB TCP

<img src="icons/shizuku-plus.png" alt="Icono de Shizuku+" width="64"/>

Instala la versión adecuada desde [Shizuku+](https://github.com/thejaustin/ShizukuPlus). El proyecto original conserva su autoría; ADB Link no lo incluye ni lo modifica.

En la versión observada: **Shizuku+ → Configuración → Startup & Behavior / Inicio y comportamiento**. Dentro encontrarás las secciones de arranque, red y actividad.

| Ajuste | Valor de la configuración probada | Función |
|---|---|---|
| **Iniciar al arrancar / Start on boot** | **Activado** | Intenta recuperar el servicio tras el arranque cuando se cumplen sus requisitos. |
| **Perro guardián / Watchdog** | **Activado** | Intenta recuperar Shizuku+ después de un fallo. No crea una conexión ADB que Android no permita iniciar. |
| Red → **Modo TCP / TCP mode** | **Activado** | Utiliza el transporte TCP nativo después de la preparación. |
| Red → **Puerto TCP / TCP port** | **5555**, o vacío si indica **Predeterminado (5555)** | Puerto que comprueba ADB Link y al que se conecta el PC. |
| Opciones de proxy ADB local o «on-device» que requieran root | **Desactivadas** | No se usaron para este método sin root. |

**Aplicar Modo TCP puede pedir reiniciar el servicio de Shizuku+, que no es lo mismo que reiniciar el teléfono.** Hazlo en una Wi-Fi de confianza y deja que termine la preparación. El propio resumen de Modo TCP indica que Shizuku+ debe haberse iniciado al menos una vez desde el último reinicio del móvil.

### La opción de apagado automático: comprueba su efecto

En la versión probada aparecía **Auto-disable USB debugging** dentro de **Activity & Status**. El nombre puede resultar confuso: en el código examinado, al finalizar la preparación inalámbrica, esa preferencia también hacía que `adb_wifi_enabled` volviera a `0`. Se conservó activada porque evitaba avisos de depuración inalámbrica al visitar otras redes.

No actives a ciegas una opción solo por tener un nombre parecido: la etiqueta y el efecto pueden cambiar entre versiones. El estado que se verificó fue **depuración inalámbrica TLS apagada y ADB TCP 5555 todavía respondiendo**. Si tu versión no consigue ese resultado, mantén la preparación manual de la [guía](GUIA.md) y registra la limitación; no presupongas que apagar un interruptor deja TCP disponible.

Estas rutas y etiquetas se contrastaron con la interfaz y con [el código de Shizuku+](https://github.com/thejaustin/ShizukuPlus/tree/master/manager/src/main). No se garantiza el mismo comportamiento en todos los fabricantes.

## 3. Android: autorización inicial y DNS

1. Conecta una **Wi-Fi de confianza** para la preparación inicial.
2. En **Opciones de desarrollador → Depuración inalámbrica**, empareja únicamente tu PC. Sigue los dos pasos separados de la [guía inicial](GUIA.md#2-activar-adb-la-primera-vez-sin-cable): vinculación y conexión.
3. El puerto temporal de vinculación **no es** el puerto temporal de conexión; ninguno debe confundirse con el **5555** de TCP nativo.
4. Mantén el DNS privado con tu propio proveedor. No hace falta cambiarlo para copiar esta configuración.
5. Comprueba que Android mantiene la autenticación de ADB y autoriza únicamente dispositivos que reconozcas.

Normalmente se conserva el emparejamiento. Puede ser necesario repetirlo si revocas dispositivos, borras claves, cambias de PC o Android pierde esa autorización. Tras reiniciar, no asumas que los servicios siguen activos: compruébalos.

Android documenta el [emparejamiento inalámbrico oficial](https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi). La recuperación posterior con Shizuku+ descrita aquí es el resultado de nuestra prueba concreta.

## 4. ADB Link: comprobar y mostrar

<img src="icons/adb-link.png" alt="Icono ADB Link: símbolo ADB con cuatro arcos de estado" width="96"/>

Abre **ADB Link** y utiliza estos controles:

| Control real de la app | Qué debes hacer |
|---|---|
| **Activar monitor y comprobar** | Pulsarlo cuando ADB esté preparado. El resultado esperado es **ADB responde en este móvil**. |
| **Permitir superposición** | Autorizarlo si quieres el punto de actividad sobre otras apps. |
| **Ver también en el bloqueo** | Opcional: Android pedirá activar manualmente **Punto de Codex en el bloqueo** en Accesibilidad. Solo dibuja; no lee ventanas, eventos, capturas ni gestos. |
| Notificaciones de Android | Puedes dejarlas silenciosas u ocultarlas. No se te volverá a pedir activarlas al abrir la app. |
| **Ocultar solo el aviso ADB** | Oculta el monitor; **no detiene ADB**. |
| **Ocultar solo el punto** | Oculta el semáforo; **no detiene el trabajo ni la conexión**. |

<img src="dashboard.png" alt="Captura real de ADB Link en un emulador de pruebas" width="320"/>

Captura real de un emulador, sin datos personales. El icono de lanzamiento se actualizó en beta 2; la pantalla mantiene estos controles.

La entrada **ADB Link** de «Aplicaciones activas» puede estar presente porque funciona cualquiera de sus dos servicios. Por sí sola no confirma ADB: para eso consulta el aviso **ADB** o realiza la comprobación en la app.

## 5. PC: conectar y vincular el semáforo

Instala [Platform Tools](https://developer.android.com/tools/releases/platform-tools) y conecta Tailscale. Después, usando tus propios datos:

```powershell
adb connect IP_TAILSCALE_DEL_MOVIL:5555
adb -s IP_TAILSCALE_DEL_MOVIL:5555 shell getprop ro.serialno
```

Verifica el teléfono antes de trabajar. Si quieres el punto de Codex, configura el relé del PC con ese destino y su número de serie. Las órdenes y el alcance del relé están en [Punto de Codex, opcional](GUIA.md#punto-de-codex-opcional).

| Color | Úsalo cuando… |
|---|---|
| 🔵 Azul | Trabajas en segundo plano, sin ocupar la pantalla. |
| 🟣 Morado | Vas a abrir apps, tocar, desplazar o probar la interfaz. |
| 🟡 Amarillo | Necesitas que el propietario responda. |
| 🔴 Rojo | Terminas, paras o dejas de recibir señales de actividad. |

## Comprobación final

- Tailscale está conectado en los dos dispositivos.
- El PC recibe una respuesta ADB y coincide el número de serie.
- ADB Link detecta el protocolo local en 5555.
- Después de apagar la Wi-Fi, una nueva conexión ADB por Tailscale sigue funcionando con datos móviles.
- Si reinicias y ADB deja de responder, vuelves a la Wi-Fi de confianza y compruebas la recuperación; no das por hecho que Tailscale lo inicia.

No abras puertos del router. Ocultar los indicadores o desconectar Tailscale no garantiza que Android ADB haya dejado de escuchar en otras interfaces. Consulta [Seguridad y límites](GUIA.md#seguridad-y-límites).
