# Insomnio

Mod para **Fabric 1.20.1** inspirado en el cambio de dificultad de las "pesadillas" del DEDsafio Minecraft 4: si no duermes, las pesadillas vienen por ti, te agarran, te suben al cielo y te sueltan.

Las pesadillas usan el modelo y las animaciones del **Subterranodon de Alex's Caves**, portados al mod (con créditos, bajo GPL-3.0) y con una textura espectral propia. **No hace falta instalar Alex's Caves.**

> Es un mod de fans, sin relación con ElDed, Eufonia Studio ni los autores de Alex's Caves. La investigación sobre la mecánica original y las decisiones de diseño están en [`INVESTIGACION.md`](INVESTIGACION.md).

## Requisitos

| Mod | Versión |
|---|---|
| Minecraft | 1.20.1 |
| Fabric Loader | ≥ 0.16.10 |
| Fabric API | ≥ 0.92.11 |

El mod no depende de ningún otro mod aparte de Fabric API. Debe estar en el **servidor y en los clientes**.

---

## Mecánicas

### 1. Insomnio

El mod cuenta el tiempo que llevas sin dormir. El contador se guarda en tu jugador, así que sigue igual al reconectar.

| Nivel | Tiempo sin dormir | Efectos | Pesadillas |
|---|---|---|---|
| 0 · Descansado | < 2 días | — | — |
| 1 · Desvelado | 2 días | Viñeta oscura leve. Aleteos y susurros ocasionales. | 1. Solo acecha volando en círculos lejos; no ataca. |
| 2 · Insomne | 4 días | Viñeta más fuerte. Lentitud I y Fatiga de minería I intermitentes. | Hasta 2. Pueden agarrarte; el forcejeo es fácil. |
| 3 · Delirio | 6 días | Lo anterior, más Oscuridad en pulsos y Náusea breve. **No puedes dormir en una cama normal.** | Hasta 4, en enjambre y más rápidas. El forcejeo es difícil. |

(1 día de Minecraft = 20 minutos reales.)

- **Dormir** en una cama (al menos 5 s) o **morir** pone el contador en 0.
- El insomnio es un **efecto de estado**, **Insomnio I / II / III**, como Velocidad o Fuerza. Aparece arriba a la derecha y en el inventario, con un icono por nivel (ojo bien abierto → ojo entrecerrado → ojo cerrado con las tres marcas del III) y duración ∞ mientras el contador lo mantenga.
- Los **efectos adicionales** (Lentitud, Fatiga de minería, Oscuridad, Náusea) se aplican aparte, según el nivel del Insomnio.
- La **leche** quita el icono un instante, pero el contador vuelve a aplicar el efecto enseguida: solo dormir lo cura.
- `/effect give @s insomnio:insomnio <segundos> <0-2>` da Insomnio temporal (amplificador 0 = I). Mientras dure, cuenta como ese nivel si es mayor que el del contador.
- Los **phantoms vanilla** se desactivan (`doInsomnia=false`) la primera vez que se carga cada mundo con el mod. En un mundo donde vuelvas a activarlos, el mod no lo cambia de nuevo.

### 2. Las Pesadillas

- **Cuándo aparecen.** De noche, o en lugares con luz ≤ 7 (cuevas), cerca de jugadores con nivel ≥ 1. Aparecen detrás de ti, fuera de tu campo de visión.
- **A quién persiguen.** Solo al jugador que las "soñó". Los demás jugadores las ven y pueden pegarles.
- **Cuándo se desvanecen** (en humo, con un sonido):
  - Con luz solar directa (al amanecer).
  - Si su soñador baja a nivel 0.
  - Si su soñador se desconecta o cambia de dimensión.
- No se guardan con el mundo: son sueños.

### 3. El agarre: "te agarran, te llevan y te matan"

1. A partir del nivel 2, una pesadilla que acecha se lanza **en picada** con un chillido.
2. Si te alcanza, te **sujeta con las garras**. No puedes bajarte con Shift.
3. **Sube rápido** mientras se aleja. Mientras tanto, la pantalla tiembla, oyes latidos y tienes Oscuridad.
4. Al subir **40 bloques** (o pasados 12 s) **te suelta** y la caída te mata.
5. Si no hay caída posible (techo, el Nether o agua debajo), **te mata directamente**.
6. El mensaje de muerte es: **"\<jugador\> fue llevado por sus pesadillas"**.

No te agarran si estás en creativo/espectador, volando con élitros, dentro de una zona de **luz ≥ 12**, o si ya te está cargando otra.

---

## Cómo librarte de las pesadillas

### A) Forcejeo (durante el agarre)

- Aparece una **barra** en el centro de la pantalla. **Machaca ESPACIO** para llenarla antes de llegar a la altura de muerte.
  - La barra se vacía sola: despacio en nivel 2 y rápido en nivel 3.
  - **Golpear** a la pesadilla que te carga suma progreso extra.
- **Si la llenas:**
  - La pesadilla te suelta y queda **aturdida** unos segundos. Después tarda el doble en volver a atacar.
  - Recibes **Caída Lenta**: 5 s, y se renueva mientras sigas en el aire para que no mueras por la caída.
- **Si matas** a la pesadilla mientras te carga, también caes con Caída Lenta.
- **Anti-trampas:** el cliente solo envía "pulsé la tecla". El servidor limita cuántos pulsos acepta por segundo y es quien calcula la barra.
- **Cambiar la tecla:** en `teclaForcejeo` de la config, por ejemplo `key.keyboard.f` o `key.mouse.right`. No aparece en Controles a propósito: compartiría el ESPACIO con la tecla de saltar y vanilla dejaría de activar el salto.

### B) La luz

- Las pesadillas **evitan las zonas con luz ≥ 12**: no entran, huyen de ellas y no pueden agarrarte si estás parado en una.
- **Farol de Vigilia:** se fabrica **vacío y apagado**. Hay que cargarlo con polvo de glowstone para que funcione.
  - **Cada polvo de glowstone** le da 2,5 min de combustible; con **8 polvos** queda lleno (20 min).
  - **Su luz depende del combustible**: lleno da luz 15, y mientras menos le quede, menos alumbra (vacío, 0). La zona segura también se encoge: 6 bloques lleno, proporcional por debajo. Vacío no ahuyenta nada.
  - La textura cambia según la carga: apagado (oscuro), tenue (luz 1–7) y encendido (luz 8–15). La barra del item muestra cuánto le queda.
  - **En la mano** gasta combustible mientras lo sostienes. **Clic derecho al aire** lo recarga con 1 polvo de glowstone del inventario; **Shift + clic derecho**, con todos los que quepan. En creativo pide el polvo pero no lo gasta.
  - **Clic derecho sobre un bloque lo coloca**, de pie o colgado del techo como el farol vanilla. **Colocado también gasta combustible** y se va apagando poco a poco. Clic derecho al farol con polvo de glowstone en la mano lo recarga (Shift: todo lo que quepa). Al romperlo (con cualquier herramienta, más rápido con pico) vuelve con el combustible que le quedaba.
  - **En la mano ilumina con shaders**: Iris toma la luz del bloque del item (15). Sin shaders, instala un mod de luz dinámica como LambDynamicLights; el mod trae `assets/insomnio/dynamiclights/item/farol_vigilia.json` para él. Esos mods no leen el combustible, así que en la mano alumbra aunque esté vacío.

### C) Curar el insomnio

| Remedio | Efecto |
|---|---|
| **Dormir en cama** | En niveles 0–2 resetea todo. |
| **Atrapasueños** (bloque) | Colocado a **≤ 3 bloques de la cama**, te deja dormir aunque estés en Delirio (nivel 3). |
| **Té de Valeriana** | Bébelo para **bajar 1 nivel** de insomnio. Enfriamiento de 5 min. Deja la botella de vidrio. |

La **Pluma Onírica** se craftea (ver Recetas) o es un drop raro de las pesadillas cuando las mata un jugador: 12 %, +5 % por nivel de Botín. También pueden soltar membrana de phantom.

---

## Recetas

**Farol de Vigilia** (con forma)
```
 [glowstone]
[amatista] [linterna] [amatista]
 [glowstone]
```
2 polvo de glowstone, 2 fragmentos de amatista, 1 linterna.

**Atrapasueños** (con forma)
```
[palo]   [cuerda]  [palo]
[cuerda] [pluma]   [cuerda]
         [cuerda]
```
2 palos, 4 cuerdas, 1 Pluma Onírica.

**Pluma Onírica** (sin forma)
```
[pluma] [fragmento de amatista] [perla de ender]
```

Todas las recetas aparecen en el libro de recetas al conseguir alguno de sus ingredientes.

En creativo, todos los objetos del mod están juntos en la pestaña **Insomnio** (icono de la Pluma Onírica). También siguen en sus pestañas vanilla.

**Té de Valeriana** (sin forma)
Botella de agua + 2 flores pequeñas (cualquiera) + azúcar.

---

## Comandos (nivel de permiso 2)

| Comando | Qué hace |
|---|---|
| `/insomnio set <jugador> <0-3>` | Pone al jugador al inicio de ese nivel. |
| `/insomnio dias <jugador> <días>` | Fija los días sin dormir (admite decimales). |
| `/insomnio get <jugador>` | Muestra días y nivel. |
| `/insomnio reset <jugador>` | Vuelve a 0 y quita el efecto. |
| `/effect give <jugador> insomnio:insomnio <segundos> <0-2>` | Insomnio I-III temporal. |
| `/summon insomnio:pesadilla` | Invoca una pesadilla. Si no tiene soñador, adopta al jugador más cercano. También hay huevo generador. |

### Probar rápido en el juego
```
/time set midnight
/insomnio set @s 2        → en unos segundos aparece una pesadilla detrás de ti
/insomnio set @s 3        → enjambre; intenta dormir en una cama
/give @s insomnio:farol_vigilia
/give @s insomnio:atrapasuenos
/give @s insomnio:te_valeriana
```
Usa supervivencia: en creativo no te atacan ni te agarran.

---

## Configuración: `config/insomnio.json`

Se crea al iniciar el juego. Si falta alguna opción, se rellena con el valor por defecto. Los cambios se aplican al reiniciar. En multijugador manda la config del servidor; las opciones de HUD, viñeta, sonidos y `teclaForcejeo` son del cliente.

| Opción | Defecto | Descripción |
|---|---|---|
| `diasNivel1` / `2` / `3` | 2 / 4 / 6 | Días sin dormir para cada nivel. |
| `desactivarPhantomsVanilla` | true | `doInsomnia=false` la primera vez que se carga cada mundo. |
| `intervaloEfectosNivel2`, `probabilidadEfectosNivel2`, `duracionLentitudFatiga` | 600, 0.5, 160 | Lentitud y Fatiga intermitentes (en ticks). |
| `intervaloOscuridadNivel3`, `duracionOscuridadNivel3` | 400, 100 | Pulsos de Oscuridad. |
| `intervaloNauseaNivel3`, `duracionNauseaNivel3` | 900, 140 | Náusea breve. |
| `maxPesadillasNivel1` / `2` / `3` | 1 / 2 / 4 | Máximo de pesadillas por jugador. |
| `intervaloSpawn`, `probabilidadSpawn`, `luzMaximaSpawn` | 100, 0.4, 7 | Intentos de aparición. |
| `vidaPesadilla`, `velocidadVuelo`, `multiplicadorVelocidadNivel3` | 24, 0.45, 1.4 | Atributos de la pesadilla. |
| `radioAcechoNivel1` / `2` / `3` | 26 / 16 / 12 | Radio del círculo de acecho. |
| `cooldownPicadaNivel{2,3}{Min,Max}` | 160–320 / 80–160 | Espera entre picadas (ticks). |
| `duracionMaximaPicada`, `multiplicadorVelocidadPicada` | 80, 2.2 | La picada. |
| `alturaSoltar`, `tiempoMaximoCarga` | 40, 240 | Altura (bloques) y tiempo máximo (ticks) de la carga. |
| `velocidadSubidaNivel2` / `3`, `velocidadAlejarse` | 0.3 / 0.4, 0.2 | Velocidad de la carga (bloques/tick). |
| `progresoPorPulso`, `vaciadoNivel2`, `vaciadoNivel3`, `progresoPorGolpe` | 0.07, 0.006, 0.016, 0.15 | Forcejeo; la barra va de 0 a 1. |
| `ticksMinimosEntrePulsos` | 2 | Anti-macro: máximo 10 pulsos/s. |
| `ticksAturdida`, `duracionCaidaLentaTrasForcejeo` | 60, 100 | Después de liberarte. |
| `teclaForcejeo` | `key.keyboard.space` | Tecla del forcejeo. |
| `luzSegura`, `radioFarol` | 12, 6 | La luz que ahuyenta y el radio de la zona del farol lleno. |
| `combustibleMaximoFarol`, `combustiblePorGlowstone` | 24000, 3000 | Combustible del farol (ticks): 20 min lleno, 2,5 min por polvo. |
| `radioAtrapasuenos`, `cooldownTe` | 3, 6000 | Curas. |
| `vinietaNivel1` / `2` / `3` | 0.35 / 0.6 / 0.85 | Intensidad de la viñeta. |
| `probabilidadSonidoAmbiente` | 0.002 | Aleteos y susurros (por tick, × nivel). |

---

## Personalizar con resource packs

| Recurso | Qué cambia |
|---|---|
| `assets/insomnio/textures/entity/pesadilla.png` (+ `pesadilla_emisiva.png`, opcional) | Reemplaza la textura de la pesadilla. Usa el mapa UV del modelo (256×256, el mismo del Subterranodon). |
| `assets/insomnio/sounds.json` | Eventos `ambiente.*` y `pesadilla.*`. |
| `assets/insomnio/textures/mob_effect/insomnio.png`, `insomnio_2.png`, `insomnio_3.png` | Iconos del efecto Insomnio I, II y III (18×18). |
| `assets/insomnio/textures/gui/vinieta.png` | La viñeta del HUD. |

---

## Compilar

Gradle 9.7.1 se ejecuta con **JDK 21 o superior**; el mod se compila a Java 17.

```bash
./gradlew build        # jar en build/libs/
./gradlew runClient    # cliente de desarrollo
./gradlew runServer    # servidor de desarrollo
```

- Las texturas de los objetos se generan con `java tools/GenerarTexturas.java` y la de la pesadilla con `java tools/GenerarTexturaPesadilla.java`. Todo el arte está definido en esos archivos.

## Créditos y licencias

- **Este mod se distribuye bajo [GPL-3.0](LICENSE)** (texto completo en `LICENSE`).
- **Modelo y animaciones de la pesadilla:** portados de `SubterranodonModel` de [Alex's Caves](https://www.curseforge.com/minecraft/mc-mods/alexs-caves) (Alexthe668 y Noonyeyz; versión Fabric [Alex's Caves Continued](https://modrinth.com/mod/alexs-caves-continued) de Codx.io), con licencia GPL-3.0 / LGPL-3.0. Se modificaron el 2026-11-09 para usar `ModelPart` de vanilla en lugar de Citadel. Detalles en [`CREDITOS.md`](CREDITOS.md).
- **No** se incluyen texturas ni sonidos de Alex's Caves: la textura de la pesadilla es propia (pintada por `tools/GenerarTexturaPesadilla.java` sobre el mismo mapa UV) y los sonidos son de Minecraft.
- Técnica de agarre inspirada en [Phantasmic Flight](https://modrinth.com/mod/phantasmic-flight), de ThePotatoArchivist.
- Inspiración: DEDsafio Minecraft 4, de ElDed / Eufonia Studio. Proyecto de fans no oficial.
