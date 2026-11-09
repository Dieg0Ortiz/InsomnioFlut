# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [0.3.0] - 2026-11-09

### Eliminado
- **Ya no depende de Alex's Caves ni de CodxLib.** Basta con Fabric API.
  - Se quitaron la marioneta de cliente (`MarionetaSubterranodon`), el accessor mixin, la textura generada en tiempo de ejecución (`TexturaPesadilla`) y la descarga y verificación de jars en `build.gradle`.

### Añadido
- **Farol de Vigilia colocable** (`insomnio:farol_vigilia`, bloque + block entity).
  - Se coloca de pie o colgado, como el farol vanilla (usa sus modelos plantilla con textura propia).
  - Encendido da luz 15 y la zona segura de `radioFarol` bloques. Las posiciones de los faroles cargados se registran con `ServerBlockEntityEvents`.
  - Colocado no gasta combustible. Lo guarda en el block entity y la loot table lo copia de vuelta al item al romperlo.
  - Clic derecho con polvo de glowstone lo recarga; partículas de end rod mientras está encendido.
- **Luz en la mano con shaders.** El item ahora es un `BlockItem` y el estado por defecto del bloque es encendido (luz 15), que es lo que Iris usa para iluminar el item en la mano. Incluye `dynamiclights/item/farol_vigilia.json` para LambDynamicLights.
- Receta de la **Pluma Onírica** (sin forma): pluma + fragmento de amatista + perla de ender. Antes solo caía de las pesadillas (12 %), así que el Atrapasueños casi no se podía craftear.
- Pestaña del creativo **Insomnio** (`insomnio:insomnio`) con todos los objetos del mod; también siguen en sus pestañas vanilla.
- Logros de receta (`advancements/recipes/misc/`): las recetas del Atrapasueños, la Pluma Onírica, el Farol de Vigilia y el Té de Valeriana aparecen en el libro de recetas al conseguir alguno de sus ingredientes.

### Cambiado
- **Licencia: GPL-3.0** (antes "All-Rights-Reserved"). Se añaden `LICENSE` y `CREDITOS.md`, que van dentro del jar.
- **Modelo propio de la pesadilla** (`PesadillaModelo`): port a `ModelPart` vanilla de `SubterranodonModel` de Alex's Caves, con créditos a Alexthe668 y Noonyeyz.
  - Misma geometría, puntos de giro, mapa UV y animaciones de vuelo.
  - Reproduce el render de cría con el que siempre se vio (escala 0,35, cabeza 1,5×). Comprobado lado a lado con la versión anterior.
- **Textura propia** `textures/entity/pesadilla.png` y `pesadilla_emisiva.png`, generada por `tools/GenerarTexturaPesadilla.java` sobre el mismo mapa UV. Ahora es un archivo normal que un resource pack puede reemplazar.
- **Sonidos de la pesadilla:** eventos vanilla del phantom con tono grave, en lugar de los del Subterranodon.
- **El Farol de Vigilia se fabrica vacío y apagado** (sin NBT = 0 de combustible). Hay que cargarlo con polvo de glowstone.
- **Su luz depende del combustible.** El bloque usa la propiedad `level` (0–15) en lugar de `lit`.
  - `luz = ceil(15 · combustible / máximo)`, al menos 1 mientras quede algo.
  - El radio de la zona segura escala igual, en la mano y colocado.
- **Colocado gasta combustible** (block entity con ticker) y se va apagando poco a poco. Un farol puesto con `/setblock` sin combustible se apaga solo.
- Tres texturas según la carga: apagado, **tenue** (luz 1–7) y encendido (luz 8–15), en item y bloque.
- **Recarga.** Shift + clic derecho mete todo el polvo de glowstone que quepa (en la mano o sobre el farol colocado). En creativo pide el polvo pero no lo gasta; antes clic derecho al aire lo recargaba gratis.
- **Config:** `combustibleMaximoFarol` 6000 → 24000 (20 min) y `combustiblePorGlowstone` 1500 → 3000 (8 polvos lo llenan). Un `config/insomnio.json` existente conserva sus valores.
- **Texturas nuevas** para el Farol de Vigilia (encendido y apagado, item y bloque), la Pluma Onírica, el Té de Valeriana y el Atrapasueños, con más sombreado al estilo de los objetos vanilla.
  - Siguen generándose desde código propio en `tools/GenerarTexturas.java`; no copian texturas de Minecraft.
- La clave de traducción del farol pasa a `block.insomnio.farol_vigilia`.

### Corregido
- Iconos del efecto en el orden correcto: el ojo abierto es Insomnio I y el ojo cerrado con las tres marcas es Insomnio III (estaban invertidos).

## [0.2.0] - 2026-10-28

### Cambiado
- **El insomnio ahora es un efecto de estado**: `insomnio:insomnio`, con niveles **Insomnio I / II / III** (amplificador 0–2), como Velocidad o Fuerza.
  - El contador de días sin dormir lo aplica con duración infinita y lo sube o baja al cambiar de nivel. Dormir lo quita.
  - Se ve arriba a la derecha y en el inventario, con un icono distinto por nivel (texturas del autor en `textures/mob_effect/`: `insomnio`, `insomnio_2`, `insomnio_3`). Un mixin de cliente en `StatusEffectSpriteManager` elige el icono según el nivel.
  - También se puede dar con `/effect give <jugador> insomnio:insomnio <segundos> <0-2>`. Cuenta el nivel mayor entre el efecto y el contador.
  - La leche lo quita solo un instante: el contador lo vuelve a aplicar.
  - Los efectos adicionales (Lentitud y Fatiga de minería en II; Oscuridad y Náusea en III) siguen aplicándose aparte.
- El cliente lee el nivel del propio efecto (vanilla ya lo sincroniza). Se quitó el paquete S2C `insomnio:nivel`.

### Eliminado
- El ojo junto a la hotbar, sus texturas `gui/ojo_0..3` y las opciones `hudMostrarOjo`/`hudOjoOffsetX`/`hudOjoOffsetY`. Lo reemplaza el icono del efecto.

## [0.1.0] - 2026-10-28

### Añadido
- **Documentación**: README con todas las mecánicas, recetas, comandos, opciones de configuración y personalización con resource packs.
- Traducciones `es_mx` y `en_us` completas (31 claves cada una).
- **Pluma Onírica** (`insomnio:pluma_onirica`).
  - Drop raro de la pesadilla al matarla un jugador: 12 %, +5 % por nivel de Botín.
  - La pesadilla también puede soltar 0–1 membrana de phantom.
- **Atrapasueños** (`insomnio:atrapasuenos`).
  - Bloque decorativo sin colisión.
  - A ≤ 3 bloques de una cama permite dormir en nivel 3 (Delirio).
  - Receta: 2 palos, 4 cuerdas y 1 Pluma Onírica.
- **Té de Valeriana** (`insomnio:te_valeriana`).
  - Se bebe y baja el insomnio 1 nivel; deja una botella de vidrio.
  - Enfriamiento de 5 min.
  - Receta: botella de agua, 2 flores pequeñas y azúcar.
- **Luz que ahuyenta.**
  - Las pesadillas huyen de las zonas con luz ≥ 12, abren su círculo para no entrar en ellas y no aparecen dentro.
  - No pueden agarrarte si estás parado en luz ≥ 12.
- **Farol de Vigilia** (`insomnio:farol_vigilia`).
  - Sostenido en cualquier mano y con combustible, crea una zona segura de 6 bloques alrededor del jugador.
  - Gasta combustible mientras lo sostienes: 5 min llenos. Clic derecho recarga 75 s por cada polvo de glowstone del inventario.
  - Barra de combustible, modelo encendido/apagado y partículas.
  - Receta: linterna + 2 polvos de glowstone + 2 fragmentos de amatista.
- **Forcejeo (QTE) durante el agarre.**
  - Una barra en el HUD que se llena pulsando la tecla configurada (`teclaForcejeo`, ESPACIO por defecto) y se vacía sola: rápido en nivel 3, lento en nivel 2.
  - Golpear a la pesadilla que te carga suma progreso extra.
  - El cliente solo envía pulsos (C2S `insomnio:pulso`). El servidor limita la frecuencia, calcula la barra y la envía (S2C `insomnio:forcejeo`).
  - Al llenarla, la pesadilla te suelta y queda aturdida 3 s (luego espera el doble para volver a atacar).
  - Tras soltarte recibes Caída Lenta 5 s, que se renueva mientras sigas en el aire para que la caída no te mate. Lo mismo pasa si la pesadilla muere o se desvanece mientras te carga.
- **Mecánica de agarre.**
  - Desde el nivel 2, la pesadilla se lanza en picada tras una espera aleatoria (más corta en nivel 3).
  - Si te alcanza, te monta en sus garras y no puedes bajarte con Shift (mixin en `PlayerEntity#shouldDismount`).
  - Sube rápido mientras se aleja. Al subir 40 bloques o tras 12 s te suelta y mueres por la caída.
  - Te mata directamente con el daño propio `insomnio:pesadilla` si no hay caída posible: techo, el Nether o agua debajo.
  - La muerte por la caída (o por el vacío) se convierte en el mensaje "<jugador> fue llevado por sus pesadillas".
  - Mientras te carga: Oscuridad, temblor de cámara, latidos y el aviso "¡Una pesadilla te lleva!".
  - Si la pesadilla muere o se desvanece mientras te carga, te suelta con Caída Lenta.
- **Entidad Pesadilla** (`insomnio:pesadilla`): mob volador hostil propio.
  - Usa el modelo y las animaciones del Subterranodon de Alex's Caves mediante una "marioneta" de cliente y un accessor mixin. No modifica al Subterranodon.
  - Textura espectral propia, generada en tiempo de ejecución a partir del mapa UV de AC, más una capa emisiva. Es translúcida con parpadeo y reemplazable por resource pack (`insomnio:textures/entity/pesadilla.png`).
  - Solo persigue a su soñador (UUID). Si se invoca con huevo o `/summon`, adopta al jugador más cercano.
  - Acecha volando en círculos (más lejos en nivel 1) y respeta el techo en cuevas.
  - Se desvanece en humo con sonido al darle el sol, si su soñador baja a nivel 0 o si se desconecta. No se guarda con el chunk.
  - Sonidos que reutilizan por referencia los eventos del Subterranodon, con tono más grave.
  - Huevo generador en la pestaña de huevos.
- **Aparición de pesadillas** cerca de jugadores con nivel ≥ 1: de noche o con luz ≤ 7, detrás del jugador (fuera de su vista), sin sol directo. Máximo 1/2/4 según el nivel; aparición y velocidad configurables.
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
