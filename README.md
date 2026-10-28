# Insomnio

Mod para **Fabric 1.20.1** inspirado en el cambio de dificultad de las "pesadillas" del DEDsafio Minecraft 4: si no duermes, las pesadillas (con el modelo del Subterranodon de Alex's Caves) vienen por ti.

> Documentación completa de mecánicas y recetas: en construcción (ver `CHANGELOG.md`).

## Requisitos
- Minecraft 1.20.1, Fabric Loader ≥ 0.16.10, Fabric API ≥ 0.92.11
- [Alex's Caves Continued](https://modrinth.com/mod/alexs-caves-continued) ≥ 1.1.3 y [CodxLib](https://modrinth.com/mod/codxlib) ≥ 1.6.0

## Compilar
Gradle 9.7.1 necesita **JDK 21 o superior** para ejecutarse (el mod se compila a Java 17).

```bash
./gradlew build        # el jar queda en build/libs/
./gradlew runClient    # cliente de desarrollo
```

La primera vez, Gradle descarga a `libs/` los jars de Alex's Caves y CodxLib desde Modrinth y verifica su SHA-1. Esos jars no se suben al repositorio (licencias LGPL-3.0 y MIT de sus autores).
