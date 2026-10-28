# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

### Añadido
- Proyecto base Fabric 1.20.1 (Yarn 1.20.1+build.10, Loader 0.16.14, Fabric API 0.92.12, Java 17).
- Dependencia obligatoria de Alex's Caves Continued 1.1.3 y CodxLib 1.6.1 (`depends` en `fabric.mod.json`).
- `build.gradle` descarga los jars a `libs/` desde Modrinth si faltan y verifica su SHA-1 (no se versionan).
- `INVESTIGACION.md` con la investigación sobre las pesadillas del DEDsafio 4, Phantasmic Flight y la estructura del jar de Alex's Caves.
- Icono del mod y generador de texturas propio (`tools/GenerarTexturas.java`).

### Notas técnicas
- Loom 1.17 / Gradle 9.7.1: Alex's Caves se compiló con Loom 1.17 y Loom 1.10 se niega a remapearlo.
- Se compila contra una copia del jar de AC sin su paquete `mixin` (colisión de nombres Yarn en `LivingEntityMixin`); en runtime se usa el jar completo.
