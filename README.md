# SecureDocs App

SecureDocs es una aplicación Android desarrollada en Kotlin utilizando **Jetpack Compose** y siguiendo la arquitectura **Clean Architecture + MVVM**. La app tiene un fuerte enfoque en seguridad y gestión documental, cumpliendo con los lineamientos de Material Design 3.

## Funcionalidades Principales y Características
- **Pantalla Inicial:** Lista documentos guardados. Permite añadir documentos mediante cámara (fotos) o seleccionando archivos de la galería/almacenamiento local de forma segura.
- **Seguridad y Encriptación:** Archivos almacenados localmente están encriptados utilizando `androidx.security.crypto.EncryptedFile` (AES256_GCM). Los metadatos de los documentos y el historial de acceso usan Jetpack Room Database de forma local.
- **Autenticación Biométrica:** Requerida a nivel UI para visualizar y descifrar el detalle de cualquier documento guardado.
- **Prevención de Capturas de Pantalla:** Implementada con flag window `FLAG_SECURE` en los recursos de la view al entrar a la pantalla protegida.
- **Visualización y Gestos:** Gesto *Pinch-to-zoom* habilitado nativamente sobre las imágenes descifradas usando stateful pan and zoom.
- **Marcas de Agua y Geolocalización:** La App recupera la ubicación del dispositivo (nivel calle con `FusedLocationProviderClient` y `Geocoder`) en el momento en que se genera el documento y añade posteriormente esta información de manera translúcida en la imagen dentro del visor seguro.
- **Registro de Acceso y Remoción temporal:** Todo evento de visualización se logea en bd de Room con fecha. Al salir de la vista de detalle, el objecto descifrado y su respectivo archivo cache temporales son limpiados para no dejar rastros en el disco en estado claro.

## Arquitectura (Clean Architecture)
El proyecto está dividido estrictamente en capas para asegurar alta mantenibilidad y de-escalabilidad:
1. **Domain (`domain/`)**: Entidades de negocio (`Document`, `AccessLog`), Interfaces Repository, y Casos de Uso atómicos encargados de una responsabilidad simple.
2. **Data (`data/`)**: Implementaciones para repositorios (`DocumentRepositoryImpl`) y las resoluciones de DAO Room y APIs location provider.
3. **Presentation (`presentation/`)**: Componentes de Jetpack Compose integrados por estado (`StateFlow`) desde ViewModels inyectados a través de **Hilt**. 
4. **DI (`di/`) e Util (`util/`)**: Reglas de dependencias y utilities como wrappers de Biometría.

## Empezando
Abre el directorio como un proyecto de Android en Android Studio. Se recomiendan compilaciones bajo SDK 34 (Android 14) y compatibilidad para versiones 13 e inferiores.

1. Espera la sincronización de Gradle Configuration
2. Ejecuta el módulo de `app` sobre tu simulador o dispositivo. Otorga los permisos pertinentes la primera vez que intentes usar la cámara o la localización.
