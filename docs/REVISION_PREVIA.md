# Migración a Java y registro de alumnos

- Se eliminaron todos los archivos fuente `.kt`.
- Se conservaron las implementaciones Java existentes para modelos, repositorio, ViewModel, ubicación, notificaciones y menú.
- Se agregaron en Java los adaptadores de carrito, pedidos y administración del menú, así como el diálogo para agregar platillos y `MainActivity`.
- Se agregó registro e inicio de sesión local de alumnos mediante SharedPreferences. La contraseña se guarda como hash SHA-256 con sal.
- Se añadieron los archivos Gradle que faltaban en el ZIP original y se configuró Java 17 con Android Gradle Plugin 8.7.3 / Gradle 8.9.

## Limitación importante

El registro de alumnos es local al dispositivo y no usa Firebase Authentication. Para una entrega demostrable permite crear e iniciar sesión con cuentas en ese teléfono; para producción, las cuentas deben migrarse a un proveedor de autenticación real.

## Verificación

Se intentó ejecutar `gradlew assembleDebug`, pero el entorno no pudo descargar Gradle desde `services.gradle.org` por falta de conexión DNS. Por ello, no se puede afirmar que el APK compile. Debe abrirse en Android Studio con JDK 17 y conexión a Internet para sincronizar y compilar. Si Android Studio muestra errores de compilación, envíame una captura del primer error y se corrige sobre esta versión.
