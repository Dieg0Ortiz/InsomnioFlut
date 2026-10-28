# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

### Añadido
- **Sistema de insomnio (3 niveles).**
  - Contador propio de ticks sin dormir guardado en el NBT del jugador (`InsomnioTicksSinDormir`); persiste al reconectar.
  - Dormir al menos 5 s en una cama o morir lo resetea a 0.
  - Niveles: Desvelado (2 días), Insomne (4 días), Delirio (6 días).
  - Nivel 2: Lentitud I + Fatiga de minería I intermitentes. Nivel 3: además, pulsos de Oscuridad y Náusea breve.
  - Nivel 3: no se puede dormir en cama ("Las pesadillas no te dejan cerrar los ojos").
  - Paquete S2C `insomnio:nivel` para sincronizar el nivel con el cliente.
  - `doInsomnia=false` la primera vez que se carga cada mundo, para que no aparezcan phantoms vanilla.
- **HUD.** Viñeta oscura que se intensifica con el nivel e icono de ojo junto a la hotbar (cerrado → abierto → rojo).
- **Sonidos ambientales** de aleteo y susurros: eventos propios `insomnio:ambiente.*` que apuntan a audios vanilla.
- **Comando de depuración** `/insomnio set|dias|get|reset <jugador> [valor]`.
- **Config** `config/insomnio.json`: días por nivel, intervalos de efectos, viñeta, HUD y sonidos.
- Traducciones `es_mx` y `en_us`.
- Proyecto base Fabric 1.20.1 (Yarn 1.20.1+build.10, Loader 0.16.14, Fabric API 0.92.12, Java 17).
- Dependencia obligatoria de Alex's Caves Continued 1.1.3 y CodxLib 1.6.1 (`depends` en `fabric.mod.json`).
- `build.gradle` descarga los jars a `libs/` desde Modrinth si faltan y verifica su SHA-1 (no se versionan).
- `INVESTIGACION.md` con la investigación sobre las pesadillas del DEDsafio 4, Phantasmic Flight y la estructura del jar de Alex's Caves.
- Icono del mod y generador de texturas propio (`tools/GenerarTexturas.java`).

### Notas técnicas
- Loom 1.17 / Gradle 9.7.1: Alex's Caves se compiló con Loom 1.17 y Loom 1.10 se niega a remapearlo.
- Se compila contra una copia del jar de AC sin su paquete `mixin` (colisión de nombres Yarn en `LivingEntityMixin`); en runtime se usa el jar completo.
