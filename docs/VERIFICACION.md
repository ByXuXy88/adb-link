# Pruebas y alcance

Versión preliminar **0.1.0-beta.2**, 4 de diciembre de 2026.

| Prueba | Resultado |
|---|---|
| Relé de estados: ciclo de vida, preguntas, interrupciones, ocultación y morado | 20 pruebas unitarias aprobadas. |
| Protocolo ADB: AUTH/CNXN, magic, checksum, longitud, truncamiento y puerto cerrado | 10 pruebas con servidor local aprobadas. |
| Android 16 emulado: los cuatro colores, ocultación, monitor independiente y conexión tras detenerlo | 9 comprobaciones aprobadas. |
| Actualización sobre Estado de Codex en Android 17 físico | Aprobada en segundo plano, sin abrir pantalla ni reiniciar. |
| Monitor integrado en el móvil real | Protocolo ADB verificado. |
| Dot integrado en el móvil real | Azul, servicio de accesibilidad y capa adjunta verificados por diagnóstico; no captura visual en esta sesión. |
| Conservación de permisos y retirada del monitor redundante | Aprobadas; ADB seguía utilizable después. |
| Pantalla de configuración unificada | Revisada en emulador; revisión física pendiente. |
| Arranque tras reiniciar con la app unificada | Pendiente. Las dos utilidades originales sí tuvieron pruebas anteriores; no equivalen a repetir esta versión. |

Antes de fusionar se habían verificado siete casos de ventanas, el bloqueo real y la recuperación tras corte de señal con Estado de Codex 1.0.3. El monitor ADB original se recuperó automáticamente tras un reinicio y la vuelta a la Wi-Fi de confianza. Son antecedentes, no pruebas universales de la versión unificada ni de otros teléfonos.

No se ha probado visibilidad en todas las pantallas protegidas, arranque en frío solo con datos, apagado fiable de adbd mediante un botón, exposición entrante por la red móvil ni un porcentaje de consumo de batería.

La primera migración no pudo iniciar el monitor desde el receptor de fondo de forma inmediata; al iniciar la sesión autorizada de trabajo se verificó el monitor integrado. La migración se repitió iniciando explícitamente esa sesión antes de comprobarlo y pasó. Android puede restringir los inicios de servicios en segundo plano: no se promete recuperación instantánea.

## Revisión beta 2

La segunda revisión cambia el icono adaptativo y la presentación documental. Conserva los servicios y permisos. Se repitieron las nueve comprobaciones del emulador y la actualización en segundo plano del móvil real: ADB, azul, accesibilidad y bytes del APK instalado pasaron. No se usó la pantalla física ni se reinició. Las pruebas unitarias del relé y del protocolo corresponden al código sin cambios funcionales de beta 1.

El esquema y las fichas de valores se dibujan desde SVG y se exportan a PNG para facilitar su lectura y descarga. Las ilustraciones no se presentan como capturas.

## Captura de la app

Captura de un emulador de pruebas, sin datos personales:

<img src="dashboard.png" alt="Panel ADB Link con monitor ADB y leyenda de colores de Codex" width="360"/>

## Esquema original

[Esquema de la configuración original facilitado por el propietario](esquema-original.jpg). El esquema principal del README resume la conexión; la guía aclara qué depende de la preparación previa y de Shizuku+.
