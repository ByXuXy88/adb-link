# Compilar y probar

[← Portada](../README.md)

Python 3.10+, JDK 17+ —probado con 21—, Android SDK 36 y Build Tools 36.0.0. El APK no incorpora bibliotecas de terceros. [Créditos y recursos](CREDITOS.md).

## Compilación sin firma

```powershell
python build.py --sdk C:\Android\sdk --jdk C:\Java\jdk-21
```

También puedes definir `ANDROID_HOME` y `JAVA_HOME` y ejecutar `python build.py`. El resultado es `build/aligned.apk`, sin firmar.

## Firma propia

Guarda tu almacén fuera del repositorio. Introduce su contraseña localmente mediante una variable de entorno, sin publicarla ni añadirla al código.

```powershell
python build.py --keystore C:\Privado\release.p12 --alias release --password-env ADB_LINK_SIGNING_PASSWORD
```

El script comprueba la firma y escribe el certificado público en `build/signature.txt`. Una identidad distinta no permite actualizar sobre un APK firmado por otra persona. El paquete `org.codex.workstatus` conserva la continuidad del indicador anterior.

## Pruebas del relé

```powershell
python -m unittest discover -s pc -p test_status.py
```

Utilizan metadatos ficticios, sin conversaciones reales ni conexión al móvil.

## Pruebas del protocolo

```powershell
javac -encoding UTF-8 -d build\protocol-tests android\AdbProtocol.java tests\ProtocolCheck.java
java -cp build\protocol-tests org.codex.workstatus.ProtocolCheck
```

Comprueban respuestas y errores con un servidor local de prueba. No envían claves ni comandos de control ADB.

## Comprobaciones en Android

Usa un dispositivo o emulador propio de desarrollo y un destino ADB explícito. Revisa los cuatro estados, ocultación manual, pérdida de señal y monitor independiente. Acuerda la disponibilidad de la pantalla y respeta las autorizaciones manuales de accesibilidad. [Resultados realmente completados](VERIFICACION.md).
