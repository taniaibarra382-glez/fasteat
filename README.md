# FastEat — Pedidos Anticipados para Cafetería

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** TecNM Campus Querétaro  
**PRD seleccionado:** FastEat — Pedidos Anticipados para Cafetería  
**Estudiante:** [Escribe tu nombre completo]  
**Periodo:** Agosto–Diciembre 2026  
**Versión:** 1.0

> **Estado de esta entrega:** este README documenta lo que se encontró implementado en el código fuente recibido. Las funciones marcadas como pendientes necesitan configuración o desarrollo adicional; no deben considerarse terminadas hasta probarlas en un dispositivo o emulador.

## 1. Visión general y roles

FastEat es una aplicación Android para consultar el menú de la cafetería, agregar productos a un carrito, enviar pedidos anticipados y consultar su avance. También incluye una vista de cocina para administrar el menú y avanzar el estado de las comandas.

### Roles disponibles

- **Estudiante:** consulta el menú por categoría, agrega productos al carrito, revisa el total, envía pedidos dentro del rango de ubicación configurado y consulta sus pedidos.
- **Cocina:** consulta las comandas, cambia su estado y administra la disponibilidad de los productos del menú.

En la versión recibida, el rol se selecciona desde el control **Estudiante / Cocina** de la pantalla principal. Se agregó registro e inicio de sesión local de alumnos. Las cuentas se guardan en el dispositivo (SharedPreferences) y la contraseña se almacena como hash SHA-256 con sal. No es Firebase Authentication ni sincroniza cuentas entre dispositivos. El modo Cocina sigue siendo un acceso de demostración.

## 2. Matriz de requisitos técnicos

| Módulo | Estado en el código recibido | Observaciones |
|---|---|---|
| Menú y carrito | Implementado | Incluye categorías, cantidades, subtotal y total. |
| Gestión de pedidos | Implementado | Permite crear pedidos y avanzar entre Recibido, Preparando, Listo y Entregado. |
| Arquitectura MVVM | Parcialmente implementada | Se identifican `MainActivity`, `FastEatViewModel` y `FastEatRepository`. |
| Persistencia NoSQL con Cloud Firestore | Código integrado, pendiente de configuración | El repositorio contiene lecturas y escrituras. No se recibió `google-services.json` ni se encontró aplicado el plugin de Google Services; sin esa configuración la app usa el almacenamiento local temporal de respaldo. |
| Firebase Storage | Pendiente | No se encontró la dependencia ni código para subir/consultar imágenes desde Firebase Storage. El menú usa URLs de imágenes externas. |
| Ubicación / geocerca | Parcial | Se obtiene la última ubicación disponible y se calcula la distancia respecto a unas coordenadas configuradas. El modo de simulación está activado inicialmente y también hay respuestas de respaldo simuladas. No se encontró registro de una geocerca del sistema mediante `GeofencingClient`. |
| Firebase Cloud Messaging (FCM) | Parcial | Existe `FastEatMessagingService` y un manejador de notificaciones. Falta configurar Firebase y probar la recepción real de mensajes push desde un emisor. |
| Notificaciones locales | Implementado en el código | Se crea un canal y se generan avisos de cambio de estado. Se debe validar el permiso en el dispositivo. |
| Registro de alumnos | Implementado localmente | Alta e inicio de sesión por nombre, matrícula, correo y contraseña; las cuentas quedan en el dispositivo. Para producción se recomienda Firebase Authentication. |
| Pruebas JUnit | Pruebas de lógica agregadas | Se prueban las transiciones y etiquetas de los estados de pedido. |
| Pruebas Espresso | Prueba de interfaz agregada | Verifica elementos principales al iniciar la pantalla. Debe ejecutarse en un emulador/dispositivo compatible. |

### Notas importantes antes de la evaluación

1. Configurar Firebase para el identificador de aplicación `com.example.fasteattania`, agregar `google-services.json` dentro de `app/` y aplicar el plugin oficial de Google Services en Gradle.
2. Implementar Firebase Storage si se requiere cargar y almacenar fotografías de los productos. Agregar solamente la dependencia no sería suficiente: también se necesita el flujo de carga y lectura de imágenes.
3. Sustituir las coordenadas de ejemplo de `location/GeofenceHelper.java` por las coordenadas verificadas de la cafetería o punto de referencia del TecNM Campus Querétaro. Confirmar el radio de 3 km con el profesor.
4. Decidir con el profesor si acepta Kotlin. El proyecto fue migrado para mantener las clases de la aplicación en Java (`.java`), sin fuentes Kotlin.
5. Las funciones de Firebase, GPS y notificaciones deben probarse en un dispositivo/emulador con la configuración correspondiente. La presencia de una clase o dependencia no demuestra por sí sola que el servicio esté operativo.

## 3. Demostración visual

Coloca aquí capturas reales del emulador o dispositivo. Se recomienda incluir:

1. Pantalla principal con el menú del estudiante.
2. Carrito con productos y total.
3. Confirmación de un pedido.
4. Pantalla de pedidos con el estado actualizado.
5. Vista de cocina y cambio de estado.
6. Gestión de disponibilidad del menú.
7. Estado de ubicación y notificación recibida, cuando estas funciones estén configuradas y probadas.

Guarda las imágenes en `docs/capturas/` y agrégalas con Markdown. Ejemplo:

```md
![Menú de FastEat](docs/capturas/menu-estudiante.png)
```

No se incluyeron capturas dentro del ZIP recibido, por lo que esta sección debe completarse con evidencias propias.

## 4. Instrucciones de compilación y ejecución

### Prerrequisitos

- Android Studio compatible con la versión de Android Gradle Plugin del proyecto.
- JDK 17.
- Android SDK instalado.
- Emulador AVD o dispositivo físico con Android 8.0 (API 26) o superior.
- Conexión a Internet para descargar dependencias y utilizar servicios Firebase.

### Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
cd fasteatTania
```

### Abrir y sincronizar

1. Abrir la carpeta del proyecto desde Android Studio.
2. Seleccionar JDK 17 para Gradle.
3. Ejecutar **Sync Project with Gradle Files**.
4. Configurar Firebase siguiendo las notas de la matriz técnica.
5. Seleccionar un emulador o conectar un dispositivo y ejecutar la configuración `app`.

### Compilar desde la terminal

En macOS/Linux:

```bash
./gradlew assembleDebug
```

En Windows:

```bat
gradlew.bat assembleDebug
```

El APK de depuración se genera normalmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para entregarlo en la carpeta `apk/`, copiarlo después de compilar:

```bash
mkdir -p apk
cp app/build/outputs/apk/debug/app-debug.apk apk/app-debug.apk
```

En Windows se puede copiar manualmente desde la ruta de salida indicada.

> La carpeta `apk/` está creada en este repositorio, pero el ZIP recibido no contenía un APK. La APK debe generarse con Android Studio/Gradle y probarse antes de subirla.

## 5. Ejecución de pruebas

### Pruebas unitarias (JUnit 4)

```bash
./gradlew test
```

### Pruebas instrumentadas de interfaz (Espresso)

Con un emulador iniciado o dispositivo conectado:

```bash
./gradlew connectedDebugAndroidTest
```

Las pruebas requieren que Gradle pueda descargar las dependencias y que exista un dispositivo/emulador compatible.

## 6. Cuentas de prueba (Demo Accounts)

El registro de alumnos agregado guarda las cuentas en el dispositivo. Para probar:

| Modo de demostración | Acceso |
|---|---|
| Estudiante | En la primera pantalla, seleccionar Registrarme. Después se puede iniciar sesión con el correo y contraseña registrados. |
| Cocina | Elegir **Continuar como cocina** en la pantalla inicial o seleccionar Cocina en el selector de rol. |

El registro local sirve para pruebas en un solo dispositivo. No constituye autenticación centralizada ni control seguro de permisos para producción.

El menú de ejemplo se carga desde el código. Cuando Firebase no está inicializado, los cambios y pedidos usan un respaldo en memoria y pueden perderse al cerrar el proceso.

## 7. Estructura del repositorio

```text
fasteatTania/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/fasteattania/
│       │   │   ├── data/model/
│       │   │   ├── data/repository/
│       │   │   ├── location/
│       │   │   ├── notification/
│       │   │   ├── ui/adapters/
│       │   │   ├── ui/dialogs/
│       │   │   ├── ui/viewmodel/
│       │   │   └── MainActivity.java
│       │   ├── res/layout/
│       │   └── AndroidManifest.xml
│       ├── test/          # JUnit 4
│       └── androidTest/   # Espresso
├── apk/                  # Colocar aquí app-debug.apk
├── docs/capturas/        # Evidencias de ejecución
├── README.md
├── build.gradle
└── settings.gradle
```

## 8. Historial de cambios (Git)

El archivo ZIP recibido no incluye la carpeta `.git`, por lo que no es posible comprobar el historial de commits previo. Después de crear el repositorio remoto, registrar cambios incrementales, por ejemplo:

```bash
git add .
git commit -m "Estructura inicial de FastEat"

git add .
git commit -m "Implementa menú, carrito y pedidos"

git add .
git commit -m "Agrega pruebas y documentación de entrega"
```

Finalmente, subir el repositorio a GitHub y verificar que sea público y que contenga el código fuente, README, capturas y APK.
