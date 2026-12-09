# FastEat — Sistema de pedidos anticipados para cafetería

## 1. Datos del proyecto

- **Proyecto:** FastEat
- **Asignatura:** Tópicos Avanzados de Programación
- **Institución:** Tecnológico Nacional de México, Campus Querétaro
- **Periodo:** Agosto–diciembre 2026
- **Lenguaje principal:** Java
- **Plataforma:** Android

## 2. Descripción general

FastEat es una aplicación móvil diseñada para facilitar los pedidos anticipados de alimentos en una cafetería escolar.

Su objetivo es permitir que los alumnos puedan registrarse, iniciar sesión, consultar los alimentos disponibles y gestionar sus pedidos desde una aplicación Android.

La aplicación busca reducir los tiempos de espera y facilitar la organización de los pedidos.

## 3. Funcionalidades implementadas

- Registro de alumnos.
- Inicio de sesión con correo electrónico y contraseña.
- Validación de los datos de registro.
- Almacenamiento de información de los alumnos en Firebase Firestore.
- Autenticación de usuarios mediante Firebase Authentication.
- Interfaz móvil desarrollada para Android.
- Consulta de las opciones de alimentos disponibles.
- Funcionalidades de pedidos de acuerdo con la implementación de la aplicación.

## 4. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java | Lenguaje de programación |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Firebase Authentication | Registro e inicio de sesión |
| Cloud Firestore | Almacenamiento de datos de alumnos |
| JUnit 4 | Pruebas unitarias |
| AndroidX Test | Pruebas instrumentadas |
| Git y GitHub | Control de versiones y publicación |

### Tecnologías complementarias

- **Firebase Storage:** pendiente de habilitación y configuración.
- **Firebase Cloud Messaging (FCM):** existe código de soporte, pero su funcionamiento completo está pendiente de validación.
- **Geofencing:** existen clases relacionadas con esta funcionalidad, pero falta comprobar su funcionamiento completo.

## 5. Identificación de la aplicación

- **Package name:** `com.example.fasteattania`
- **Archivo de configuración Firebase:** `app/google-services.json`

## 6. Estructura del proyecto

```text
FastEat/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/fasteattania/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   │   └── java/com/example/fasteattania/
│   │   │       └── FastEatTest.java
│   │   │
│   │   └── androidTest/
│   │       └── java/com/example/fasteattania/
│   │           └── FastEatInstrumentedTest.java
│   │
│   ├── build.gradle
│   └── google-services.json
│
├── docs/
│   └── capturas/
│       ├── inicio_sesion.png
│       ├── registro_alumno.png
│       ├── menu.png
│       └── pedidos.png
│
├── apk/
│   └── app-debug.apk
│
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

## 7. Capturas de pantalla

### Inicio de sesión
![Inicio de sesión](docs/capturas/inicio_sesion.png)

### Registro de alumnos
![Registro de alumnos](docs/capturas/registro_alumno.png)

### Menú de alimentos
![Menú de alimentos](docs/capturas/menu.png)

### Pedidos
![Pedidos](docs/capturas/pedidos.png)

## 8. Configuración y ejecución

1. Instalar Android Studio.
2. Descargar o clonar el repositorio.
3. Abrir el proyecto FastEat en Android Studio.
4. Verificar que el archivo `google-services.json` esté dentro de la carpeta `app`.
5. Sincronizar el proyecto con Gradle.
6. Ejecutar la aplicación en un emulador o dispositivo Android.

### Compilación del APK

En Android Studio:

1. Abrir el menú **Build**.
2. Seleccionar **Build Bundle(s) / APK(s)**.
3. Seleccionar **Build APK(s)**.
4. Esperar a que termine la compilación.

El APK generado se encuentra en:

`app/build/outputs/apk/debug/app-debug.apk`

También se incluye una copia en la carpeta `apk/` del repositorio.

## 9. Pruebas realizadas

Se agregaron y ejecutaron pruebas básicas para comprobar la configuración del proyecto.

### Pruebas unitarias — JUnit 4

Archivo: `FastEatTest.java`

- Comprobación de una operación de suma.
- Comprobación del nombre de la aplicación.

### Pruebas instrumentadas — AndroidX Test

Archivo: `FastEatInstrumentedTest.java`

- Comprobación del identificador del paquete de la aplicación.

Ambas pruebas se ejecutaron correctamente.

**Nota:** Estas pruebas son verificaciones básicas y no representan una validación completa de todos los módulos de la aplicación.

## 10. Firebase

FastEat utiliza Firebase para la administración de cuentas y almacenamiento de información de alumnos.

Se encuentran configurados:

- Firebase Authentication con correo electrónico y contraseña.
- Cloud Firestore.
- Colección `alumnos`, donde se almacenan los datos de los alumnos registrados.

Firebase Storage permanece pendiente de habilitación y configuración.

## 11. Repositorio y APK

- **Repositorio GitHub:** https://github.com/taniaibarra382-glez/fasteat
- **APK:** `apk/app-debug.apk`

## 12. Conclusión

FastEat es un proyecto de aplicación móvil desarrollado en Java para facilitar los pedidos anticipados en una cafetería escolar. Durante su desarrollo se trabajó con Android Studio, interfaces XML, Firebase Authentication, Cloud Firestore y herramientas de pruebas para Android.

El proyecto integra funciones de registro e inicio de sesión, almacenamiento de datos y una interfaz orientada a la gestión de pedidos. Además, cuenta con su código fuente, documentación, capturas de pantalla y APK dentro del repositorio de GitHub.

El desarrollo permitió aplicar los conocimientos de programación avanzada y conocer la integración de servicios en la nube en aplicaciones móviles.