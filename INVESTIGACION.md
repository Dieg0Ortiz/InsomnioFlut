# Investigación previa

Fecha de la investigación: 28 de octubre de 2026.

## 1. Las "pesadillas" del DEDsafio Minecraft 4

### Qué se encontró

- **La serie.** DEDsafio Minecraft 4 es la cuarta temporada de la serie de ElDed / Eufonia Studio.
  - El reparto se anunció a inicios de septiembre de 2026 y la serie arrancó alrededor del 21 de septiembre.
  - La gran final fue el 17 de octubre de 2026.
  - El formato es el mismo de siempre: cada día se publican "cambios de dificultad" que vuelven el mundo más hostil.
    - Fuentes: [@dedreviil](https://x.com/dedreviil/status/2095655764824137783), [@dedsafio – día 1](https://x.com/dedsafio/status/2102460263656038658), [@dedsafio – final](https://x.com/dedsafio/status/2111568397917962738).
- **Cambios de dificultad diarios.** La cuenta oficial publica cada día una imagen o resumen de los cambios ("Nuevos mobs, cambios de dificultad, momentos REVIIL...").
  - Esas publicaciones son imágenes o videos. No se pudieron leer automáticamente: X devuelve 402 sin sesión.
- **Mods de fans:**
  - [Dedsafio4 mechanics (EricReck, CurseForge)](https://www.curseforge.com/minecraft/mc-mods/dedsafio4-mechanics):
    - Su descripción pública habla de "21 cambios de dificultad en seis días de desafío": creepers electrificados, mobs más fuertes, peligros ambientales letales, el evento REVIIL con cielo rojo y meteoritos, ruletas, cajeros y correo.
    - La lista detallada solo se ve dentro del juego (pantalla "CAMBIOS"), así que no se pudo confirmar desde la web cómo implementa las pesadillas.
  - [FoxriseStudio 4](https://www.curseforge.com/minecraft/mc-mods/dedsafio-4-mod-foxrise-studio) y [Dedsafio MOD all in one](https://www.curseforge.com/minecraft/mc-mods/dedsafio-mod-all-in-one-trabajando): ninguno documenta públicamente una mecánica de pesadillas o insomnio.
- **Pesadillas en la búsqueda.** Lo único que aparece con "pesadilla" en DEDsafio 4 es un video titulado "la PESADILLA CREEPER" (día 15), que no parece relacionado.

### Conclusión

No se encontró documentación pública suficiente sobre la mecánica exacta de las pesadillas: números, días, comportamiento del mob ni forma de evitarlas. Por eso el mod sigue **el diseño propuesto en el requerimiento** y se documenta como **mecánica inspirada, no una recreación**. Las ideas del requerimiento que sí coinciden con el formato de la serie son:

| Decisión | En qué se basa |
|---|---|
| Dificultad escalonada por días sin dormir (2/4/6 días) | Formato de "cambios de dificultad" progresivos del DEDsafio y el umbral vanilla de insomnio (3 días para phantoms). |
| Mob volador con aspecto de pterodáctilo (Subterranodon de Alex's Caves) | Requerimiento: las pesadillas de la serie usan ese modelo. |
| "Te agarran, te llevan y te matan" | Requerimiento. La técnica de montar al jugador viene de Phantasmic Flight (ver abajo). |
| Formas de librarse (forcejeo, luz, atrapasueños, té) | Mecánica **inventada** para este mod; está en el README. |

## 2. Referencia técnica: Phantasmic Flight

- [Phantasmic Flight (Modrinth)](https://modrinth.com/mod/phantasmic-flight), por ThePotatoArchivist. [Código](https://github.com/ThePotatoArchivist/PhantomFall).
  - Cuando un phantom muerde al jugador, lo **monta sobre el phantom** y se lo lleva al cielo.
  - El jugador **no puede bajarse con Shift**.
  - No agarra si el jugador ya va cargado o lleva élitros.
  - El mod pone `doInsomnia` en `false` y avisa que en mundos existentes hay que hacerlo a mano.
- Qué tomamos:
  1. Agarre con `startRiding(pesadilla, true)`.
  2. Un mixin en `PlayerEntity#shouldDismount` para que Shift no baje al jugador.
  3. `doInsomnia=false` al crear el mundo.

## 3. Dependencia: Alex's Caves (Fabric) — histórico, ver sección 4

- El jar indicado es **Alex's Caves Continued 1.1.3 (Fabric 1.20.1)**: `id: alexscaves`, autores Alexthe668, Noonyeyz y Codx.io.
  - SHA-1 `73b5b2ce…f17fec76`, idéntico al publicado en [Modrinth](https://modrinth.com/mod/alexs-caves-continued).
- **Licencia: LGPL-3.0.** Los archivos `META-INF/COPYING` y `COPYING.LESSER` vienen dentro del jar.
  - Usarlo como biblioteca enlazada está permitido.
  - **No copiamos su código ni sus assets al repositorio.** El jar no se versiona (`libs/*.jar` está en `.gitignore`) y Gradle lo descarga de Modrinth verificando el SHA-1.
- **Dependencias:**
  - **CodxLib ≥ 1.3.6** (MIT): se usa la 1.6.1.
  - **Fabric API ≥ 0.92.11**.
  - Citadel **no** es una dependencia aparte: va *shaded* dentro de AC en `com.github.alexmodguy.alexscaves.citadel`.
- **Clases relevantes (inspeccionadas con `javap`):**

  | Qué | Clase |
  |---|---|
  | Entidad | `com.github.alexmodguy.alexscaves.server.entity.living.SubterranodonEntity` (extiende `DinosaurEntity` → `TameableEntity`) |
  | Modelo | `com.github.alexmodguy.alexscaves.client.model.SubterranodonModel` (extiende Citadel `AdvancedEntityModel<SubterranodonEntity>`) |
  | Renderer | `com.github.alexmodguy.alexscaves.client.render.entity.SubterranodonRenderer` (`MobEntityRenderer`, sombra 0.5) + `SubterranodonRiderLayer` |
  | Texturas | `alexscaves:textures/entity/subterranodon.png` (256×256) + variantes `_retro` y `_tectonic` |
  | Tipo de entidad | `ACEntityRegistry.SUBTERRANODON` (`Supplier<EntityType<SubterranodonEntity>>`) |

- **Animaciones.** `setupAnim` lee de la entidad:
  - `getFlyProgress`, `getFlapAmount`, `getHoverProgress`, `getFlightPitch`, `getFlightRoll`, `getTailYaw`, `getBiteProgress`, `getSitProgress`, `getDanceProgress`, `getBuryEggsProgress`, más `age` y `hasPassengers`.
  - Cada valor se interpola entre un campo `prevX` y uno `X`. Los "progress" van de 0 a 5 y el getter multiplica por 0.2.
  - En `tickRotation`:
    - `flightPitch` se acerca a `-clamp(vy,-1,1)·57.3°`, a 10° por tick.
    - `flightRoll` suma o resta 10° al girar y vuelve a 0 a 5° por tick, con límite de ±60°.
    - `tailYaw` sigue a `bodyYaw` a 8° por tick.

### Decisiones técnicas derivadas

1. **Entidad propia (`PesadillaEntity extends HostileEntity`), sin heredar de `SubterranodonEntity`.** Heredar arrastraría la doma, los huevos, la montura controlable, el baile y la IA de manada.
2. **Reutilizar el modelo con una "marioneta" de cliente.** El renderer mantiene un `SubterranodonEntity` que solo existe en el cliente (no se añade al mundo). En cada frame copia en sus campos de animación los valores de la pesadilla mediante un *accessor mixin* y llama al `SubterranodonModel` original. Así se reutilizan su modelo y sus animaciones sin modificar el Subterranodon.
3. **Compilar contra un jar de AC sin su paquete `mixin`.** AC se escribió con mappings de Mojang. Su `LivingEntityMixin` tiene un campo `prevHeadYaw` y un `@Shadow` de `LivingEntity.field_6259`, que en **Yarn** también se llama `prevHeadYaw`. tiny-remapper falla con "duplicate field" al remapear. En desarrollo se carga el jar completo.
4. **Loom 1.17 y Gradle 9.7.1.** AC se compiló con Loom 1.17 y las versiones anteriores de Loom se niegan a remapearlo.
5. **Textura espectral propia, generada en tiempo de ejecución.** No se copia ni se redistribuye la textura de AC.
   - Al recargar recursos, el cliente lee el mapa UV de AC y genera una textura nueva con **nuestra paleta**. De la textura de AC solo se usa la silueta (alfa) y la luminancia.
   - Encima va una capa emisiva propia.
   - Si un resource pack incluye `insomnio:textures/entity/pesadilla.png`, se usa esa en su lugar.

## 4. Sin dependencia de Alex's Caves (2026-11-09)

Para no obligar a instalar Alex's Caves (que añade todos sus biomas, mobs y objetos al modpack), el modelo se portó al mod.

- **Licencia.**
  - Alex's Caves original figura como **GPL-3.0** en CurseForge; Alex's Caves Continued, como **LGPL-3.0** (`COPYING` y `COPYING.LESSER` en su repo y su jar).
  - Ninguna de las páginas da una licencia aparte para el arte, así que **no se copian texturas ni sonidos**. Solo se porta el código del modelo.
  - Copiar ese código obliga a distribuir Insomnio bajo **GPL-3.0**, con el código fuente disponible y créditos. Ver `LICENSE` y `CREDITOS.md`.
- **Port.** `PesadillaModelo` reproduce con `ModelPart` de vanilla las 16 piezas de `SubterranodonModel`: mismas cajas, puntos de giro, espejos y mapa UV 256×256.
  - Citadel aplica las rotaciones en orden Z → Y → X, igual que `ModelPart` (`rotationZYX`), y el mapa UV de sus cajas es el mismo que el de `ModelPart.Cuboid`.
  - Las ayudas de animación (`walk`, `flap`, `swing`, `bob`, `faceTarget`, `progressRotationPrev`) se reimplementaron con las mismas fórmulas.
- **Hallazgo: la pesadilla siempre se vio como una cría.**
  - `EntityModel.child` vale `true` por defecto. `LivingEntityRenderer` solo lo ajustaba en nuestro modelo envoltorio, así que el `SubterranodonModel` interno se dibujaba siempre con su render de cría: escala 0,35 y cabeza 1,5×.
  - El port reproduce ese render para que se vea idéntica. Se comprobó con capturas de las dos versiones lado a lado, desde tres ángulos, en la misma posición.
- **Textura propia.** `tools/GenerarTexturaPesadilla.java` recorre cada cara de cada caja con el mismo mapa UV que `ModelPart.Cuboid` y pinta cada píxel según su punto 3D:
  - lomo oscuro y vientre más claro;
  - membranas translúcidas con venas y borde irregular;
  - cresta, aleta de la cola, ojos y dientes emisivos.
- **Sonidos.** Los de la pesadilla pasan a ser eventos vanilla del phantom con tono grave, en lugar de los del Subterranodon.
- Se quitaron la marioneta de cliente, el accessor mixin, la textura generada en tiempo de ejecución y la descarga de jars en `build.gradle`.
