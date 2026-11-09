# Créditos

## Modelo y animaciones de la pesadilla

`src/client/java/com/insomnio/client/render/PesadillaModelo.java` es un port de `SubterranodonModel` de **Alex's Caves**:

- Autores originales: **Alexthe668** (programación) y **Noonyeyz** (arte y diseño).
- Original: https://www.curseforge.com/minecraft/mc-mods/alexs-caves (GPL-3.0) · https://github.com/AlexModGuy/AlexsCaves
- Versión Fabric de la que se tomó: **Alex's Caves Continued 1.1.3**, de Codx.io (LGPL-3.0) · https://modrinth.com/mod/alexs-caves-continued · https://github.com/Codx-org/AlexsCavesContinued

Se conservan la geometría (cajas, puntos de giro y mapa UV) y las fórmulas de animación de vuelo. También el render
de cría del original (escala 0,35 y cabeza 1,5×), que es como la pesadilla se veía cuando el mod dependía de
Alex's Caves.

**Modificaciones (2026-11-09):**
- Reescrito con `ModelPart` de vanilla en lugar de `AdvancedModelBox`/`AdvancedEntityModel` de Citadel.
- Las ayudas de animación de Citadel (`walk`, `flap`, `swing`, `bob`, `faceTarget`, `progressRotationPrev`) se
  reimplementaron con las mismas fórmulas.
- Se quitaron las animaciones de suelo, sentarse, bailar, morder y enterrar huevos, porque la pesadilla siempre vuela.
- Lee los valores de animación de `PesadillaEntity` en lugar de `SubterranodonEntity`.

No se incluyen texturas, sonidos ni otros assets de Alex's Caves. La textura de la pesadilla es arte propio,
generado por `tools/GenerarTexturaPesadilla.java` sobre el mismo mapa UV.

## Otros

- Técnica de agarre inspirada en [Phantasmic Flight](https://modrinth.com/mod/phantasmic-flight), de ThePotatoArchivist.
- Inspiración: DEDsafio Minecraft 4, de ElDed / Eufonia Studio. Proyecto de fans no oficial.

## Licencia

Este mod se distribuye bajo la **GNU General Public License v3.0** (ver `LICENSE`).
