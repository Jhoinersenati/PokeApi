# PokéAPI Explorer 🚀

Una aplicación de Android moderna construida con **Jetpack Compose** que permite explorar el mundo Pokémon utilizando la [PokeAPI](https://pokeapi.co/). Este proyecto ha sido diseñado siguiendo los principios de **Clean Architecture** y el patrón de diseño **MVVM**.

## ✨ Características Implementadas

### 1. Paginación Inteligente (20 en 20)
- **Carga Incremental**: Los Pokémon se cargan en lotes de 20 para optimizar el consumo de datos.
- **Scroll Infinito**: En la pantalla principal, un detector de scroll dispara automáticamente la carga del siguiente lote cuando el usuario se acerca al final de la lista.
- **Eficiencia**: Utiliza `async` de Coroutines para obtener detalles (como tipos) en paralelo, acelerando la respuesta visual.

### 2. Sistema de Favoritos Persistente (Room)
- **Base de Datos Local**: Implementación de **Room Database** para guardar Pokémon favoritos.
- **Persistencia Real**: Los datos se mantienen guardados aunque se cierre la aplicación o se apague el dispositivo.
- **Estado Reactivo**: Si marcas un Pokémon como favorito en la pantalla de detalle, el cambio se refleja instantáneamente en la lista principal y viceversa.

### 3. Navegación por Pestañas (Bottom Bar)
- **Interfaz Moderna**: Se implementó una `NavigationBar` inferior con dos secciones:
    - **Pokémon**: Lista global paginada desde la API.
    - **Favoritos**: Filtro rápido que muestra únicamente los Pokémon guardados en la base de datos local.
- **Transiciones Suaves**: El cambio entre pestañas es instantáneo y mantiene el estado de búsqueda.

### 4. Personalización Visual (Color por Tipo)
- **Algoritmo de Color**: Cada Pokémon tiene un color de fondo dinámico en su tarjeta basado en su tipo principal (Fuego -> Rojo, Agua -> Azul, Planta -> Verde, etc.).
- **Gradientes**: Se utilizan gradientes verticales para mejorar la estética y legibilidad de las tarjetas.

### 5. Búsqueda Avanzada y Filtros
- **Multifiltro**: El buscador permite encontrar Pokémon por:
    - **Nombre** (ej. "Pikachu")
    - **Número de ID** (ej. "25")
    - **Tipo** (ej. "fuego", "volador")
- **Reactividad**: La lista se filtra en tiempo real mientras el usuario escribe.

### 6. Animaciones de Navegación
- **AnimatedNavHost**: Implementación de transiciones animadas entre pantallas.
- **Efectos**: Transiciones de desvanecimiento (Fade) para la home y deslizamiento lateral (Slide) para entrar y salir de los detalles.

---

## 🛠️ Stack Tecnológico

- **Lenguaje**: [Kotlin 2.1.0](https://kotlinlang.org/)
- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Red**: [Retrofit 2.11.0](https://square.github.io/retrofit/) + GSON
- **Persistencia**: [Room 2.6.1](https://developer.android.com/training/data-storage/room)
- **Imágenes**: [Coil 2.7.0](https://coil-kt.github.io/coil/compose/)
- **Inyección de Dependencias**: Manual mediante `ViewModelProvider.Factory`.
- **Procesamiento**: [KSP 2.1.0-1.0.29](https://kotlinlang.org/docs/ksp-overview.html)

---

## 🏗️ Estructura del Proyecto

```text
com.example.pokeapi/
├── data/               # Capa de datos
│   ├── local/          # Room DB (Entities, DAO, Database)
│   ├── remote/         # Retrofit (API Interface, DTOs, Client)
│   └── repository/     # Repositorio (Mediador entre API y Local)
├── domain/             # Modelos de dominio limpios para la UI
├── ui/                 # Capa de Interfaz de Usuario
│   ├── navigation/     # Grafo de navegación y animaciones
│   ├── screens/        # Pantallas (Pokedex, Detail)
│   └── theme/          # Colores, Tipografía y Lógica de Colores por Tipo
└── MainActivity.kt     # Punto de entrada de la aplicación
```

---

## ⚙️ Configuración y Compilación

Este proyecto ha sido optimizado para ser estable:
1. **JDK**: Requiere JDK 17 o superior (Probado exitosamente en **JDK 25**).
2. **Gradle**: Utiliza la versión **8.12.1** para mayor estabilidad.
3. **Memoria**: Se ha configurado el `gradle.properties` con `4096MB` para evitar cierres inesperados del demonio de Kotlin durante el procesamiento de Room/KSP.

---
**Desarrollado como parte de una práctica de implementación de arquitecturas móviles modernas.**
