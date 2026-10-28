package com.insomnio.entidad;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.luz.LuzSegura;
import com.insomnio.red.InsomnioRed;
import com.insomnio.registro.InsomnioSonidos;
import com.insomnio.sueno.Insomnios;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * La Pesadilla: mob volador hostil que solo persigue al jugador que la "soñó". Usa el modelo del Subterranodon de
 * Alex's Caves en el cliente, pero es una entidad propia (no hereda de SubterranodonEntity).
 */
public class PesadillaEntity extends HostileEntity {
	public enum Estado {ACECHAR, PICADA, CARGAR, ATURDIDA}

	private static final TrackedData<Byte> ESTADO = DataTracker.registerData(PesadillaEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final int TICKS_SIN_SONADOR_MAX = 40;

	@Nullable
	private UUID sonador;
	private int ticksSinSonador;
	private float anguloCirculo;
	private int sentidoCirculo = 1;
	private double alturaCirculo = 12;
	private int esperaPicada = 100;
	private int ticksEstado;
	private boolean permitirMontura;
	private double alturaInicioCarga;
	private double alturaControl;
	private Vec3d direccionHuida = Vec3d.ZERO;
	private double progresoForcejeo;
	private int ultimoPulso = -100;

	// Animación (solo cliente). Mismos rangos que los campos del Subterranodon: progresos de 0 a 5, ángulos en grados.
	public float aleteo, aleteoPrevio;
	public float pitchVuelo, pitchVueloPrevio;
	public float rollVuelo, rollVueloPrevio;
	public float colaYaw, colaYawPrevio;

	public PesadillaEntity(EntityType<? extends PesadillaEntity> tipo, World mundo) {
		super(tipo, mundo);
		setNoGravity(true);
		experiencePoints = 10;
		anguloCirculo = random.nextFloat() * MathHelper.TAU;
		sentidoCirculo = random.nextBoolean() ? 1 : -1;
		alturaCirculo = 9 + random.nextDouble() * 6;
	}

	public static DefaultAttributeContainer.Builder crearAtributos() {
		InsomnioConfig config = InsomnioConfig.get();
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, config.vidaPesadilla)
				.add(EntityAttributes.GENERIC_FLYING_SPEED, config.velocidadVuelo)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64)
				.add(EntityAttributes.GENERIC_ARMOR, 2)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 0);
	}

	@Override
	protected void initDataTracker() {
		super.initDataTracker();
		dataTracker.startTracking(ESTADO, (byte) Estado.ACECHAR.ordinal());
	}

	public Estado getEstado() {
		return Estado.values()[dataTracker.get(ESTADO)];
	}

	protected void setEstado(Estado estado) {
		dataTracker.set(ESTADO, (byte) estado.ordinal());
	}

	@Nullable
	public UUID getSonador() {
		return sonador;
	}

	public void setSonador(@Nullable UUID sonador) {
		this.sonador = sonador;
	}

	public boolean esSonador(PlayerEntity jugador) {
		return jugador.getUuid().equals(sonador);
	}

	@Nullable
	protected ServerPlayerEntity buscarSonador() {
		if (sonador == null || !(getWorld() instanceof ServerWorld mundo)) {
			return null;
		}
		PlayerEntity jugador = mundo.getPlayerByUuid(sonador);
		return jugador instanceof ServerPlayerEntity sp && sp.isAlive() && !sp.isSpectator() ? sp : null;
	}

	// --- Vuelo ---

	@Override
	public void travel(Vec3d movimiento) {
		// Sin gravedad ni fricción de suelo: la IA fija la velocidad cada tick.
		move(MovementType.SELF, getVelocity());
		setVelocity(getVelocity().multiply(0.95));
	}

	@Override
	public boolean handleFallDamage(float distancia, float multiplicador, DamageSource fuente) {
		return false;
	}

	@Override
	public boolean isClimbing() {
		return false;
	}

	@Override
	public boolean shouldSave() {
		// Las pesadillas son sueños: no se guardan con el chunk.
		return false;
	}

	protected double velocidad(int nivel) {
		double base = InsomnioConfig.get().velocidadVuelo;
		return nivel >= 3 ? base * InsomnioConfig.get().multiplicadorVelocidadNivel3 : base;
	}

	/** Gira la velocidad hacia el destino (dirección deseada * velocidad), suavizado por la aceleración. */
	protected void volarHacia(Vec3d destino, double velocidad, double aceleracion) {
		Vec3d diferencia = destino.subtract(getPos());
		Vec3d deseada = diferencia.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : diferencia.normalize().multiply(velocidad);
		Vec3d actual = getVelocity();
		setVelocity(actual.add(deseada.subtract(actual).multiply(aceleracion)));
		orientarSegunVelocidad();
	}

	protected void orientarSegunVelocidad() {
		Vec3d v = getVelocity();
		double horizontal = v.horizontalLength();
		if (horizontal > 0.01) {
			float yaw = (float) (MathHelper.atan2(v.z, v.x) * MathHelper.DEGREES_PER_RADIAN) - 90f;
			setYaw(yaw);
			bodyYaw = yaw;
			headYaw = yaw;
		}
		setPitch((float) -(MathHelper.atan2(v.y, horizontal) * MathHelper.DEGREES_PER_RADIAN));
	}

	// --- IA ---

	@Override
	protected void mobTick() {
		super.mobTick();
		if (sonador == null) {
			// Invocada con huevo o /summon: sueña con el jugador más cercano.
			PlayerEntity cercano = getWorld().getClosestPlayer(this, 64);
			if (cercano != null && !cercano.isSpectator()) {
				sonador = cercano.getUuid();
			}
		}
		ServerPlayerEntity jugador = buscarSonador();
		if (jugador == null) {
			if (++ticksSinSonador > TICKS_SIN_SONADOR_MAX) {
				desvanecer();
			}
			return;
		}
		ticksSinSonador = 0;
		setTarget(jugador);

		int nivel = Insomnios.getNivel(jugador);
		if (nivel <= 0 || expuestaAlSol()) {
			desvanecer();
			return;
		}
		switch (getEstado()) {
			case ACECHAR -> {
				acechar(jugador, nivel);
				// Nivel 1 solo acecha; desde el 2 se lanza en picada cuando se le acaba la espera.
				if (nivel >= 2 && --esperaPicada <= 0) {
					if (puedeAgarrar(jugador)) {
						iniciarPicada();
					} else {
						esperaPicada = 20;
					}
				}
			}
			case PICADA -> tickPicada(jugador, nivel);
			case CARGAR -> tickCarga(nivel);
			case ATURDIDA -> tickAturdida(nivel);
		}
	}

	// --- Forcejeo ---

	/** Pulso de la tecla de forcejeo enviado por el jugador cargado. El servidor limita la frecuencia. */
	public void recibirPulso(ServerPlayerEntity jugador) {
		if (getEstado() != Estado.CARGAR || getCargado() != jugador) {
			return;
		}
		if (age - ultimoPulso < InsomnioConfig.get().ticksMinimosEntrePulsos) {
			return;
		}
		ultimoPulso = age;
		sumarForcejeo(jugador, InsomnioConfig.get().progresoPorPulso);
	}

	protected void sumarForcejeo(ServerPlayerEntity jugador, double cantidad) {
		progresoForcejeo = Math.min(1.0, progresoForcejeo + cantidad);
		if (progresoForcejeo >= 1.0) {
			liberarPorForcejeo(jugador);
		}
	}

	protected void liberarPorForcejeo(ServerPlayerEntity jugador) {
		InsomnioConfig config = InsomnioConfig.get();
		soltarConCaidaLenta(config.duracionCaidaLentaTrasForcejeo);
		InsomnioRed.enviarForcejeo(jugador, -1f);
		setEstado(Estado.ATURDIDA);
		ticksEstado = 0;
		setVelocity(getVelocity().multiply(0.2).add(0, 0.2, 0));
		playSound(InsomnioSonidos.PESADILLA_HERIDA, 2f, 0.5f);
		if (getWorld() instanceof ServerWorld mundo) {
			mundo.spawnParticles(ParticleTypes.CRIT, getX(), getBodyY(0.5), getZ(), 20, 0.6, 0.4, 0.6, 0.3);
		}
	}

	/** Aturdida tras el forcejeo: flota sin rumbo un rato y luego vuelve a acechar con una espera más larga. */
	protected void tickAturdida(int nivel) {
		setVelocity(getVelocity().multiply(0.8).add(0, -0.01, 0));
		if (age % 5 == 0 && getWorld() instanceof ServerWorld mundo) {
			mundo.spawnParticles(ParticleTypes.SMOKE, getX(), getBodyY(1.0), getZ(), 3, 0.4, 0.1, 0.4, 0.01);
		}
		if (++ticksEstado >= InsomnioConfig.get().ticksAturdida) {
			volverAAcechar(nivel);
			esperaPicada *= 2;
		}
	}

	@Override
	public boolean damage(DamageSource fuente, float cantidad) {
		boolean danada = super.damage(fuente, cantidad);
		// Golpear a la pesadilla que te carga ayuda a soltarte.
		if (danada && !getWorld().isClient && getEstado() == Estado.CARGAR
				&& fuente.getAttacker() instanceof ServerPlayerEntity atacante && atacante == getCargado()) {
			sumarForcejeo(atacante, InsomnioConfig.get().progresoPorGolpe);
		}
		return danada;
	}

	// --- Picada ---

	protected boolean puedeAgarrar(ServerPlayerEntity jugador) {
		return !jugador.isCreative() && !jugador.isSpectator() && !jugador.hasVehicle() && !jugador.isFallFlying()
				&& !jugador.isSleeping() && !hasPassengers() && !LuzSegura.protegido(jugador);
	}

	protected void iniciarPicada() {
		setEstado(Estado.PICADA);
		ticksEstado = 0;
		playSound(InsomnioSonidos.PESADILLA_CHILLIDO, 2f, 0.9f + random.nextFloat() * 0.2f);
	}

	protected void tickPicada(ServerPlayerEntity jugador, int nivel) {
		InsomnioConfig config = InsomnioConfig.get();
		if (++ticksEstado > config.duracionMaximaPicada || !puedeAgarrar(jugador)) {
			volverAAcechar(nivel);
			return;
		}
		Vec3d objetivo = jugador.getPos().add(0, jugador.getHeight() * 0.6, 0);
		volarHacia(objetivo, velocidad(nivel) * config.multiplicadorVelocidadPicada, 0.25);
		if (getBoundingBox().expand(0.5).intersects(jugador.getBoundingBox())) {
			agarrar(jugador);
		}
	}

	protected void volverAAcechar(int nivel) {
		InsomnioConfig config = InsomnioConfig.get();
		setEstado(Estado.ACECHAR);
		ticksEstado = 0;
		int min = nivel >= 3 ? config.cooldownPicadaNivel3Min : config.cooldownPicadaNivel2Min;
		int max = nivel >= 3 ? config.cooldownPicadaNivel3Max : config.cooldownPicadaNivel2Max;
		esperaPicada = min + random.nextInt(Math.max(1, max - min + 1));
	}

	// --- Agarre y carga ---

	protected void agarrar(ServerPlayerEntity jugador) {
		permitirMontura = true;
		boolean montado = jugador.startRiding(this, true);
		permitirMontura = false;
		if (!montado) {
			volverAAcechar(Insomnios.getNivel(jugador));
			return;
		}
		setEstado(Estado.CARGAR);
		ticksEstado = 0;
		progresoForcejeo = 0;
		alturaInicioCarga = getY();
		alturaControl = getY();
		double angulo = random.nextDouble() * MathHelper.TAU;
		direccionHuida = new Vec3d(Math.cos(angulo), 0, Math.sin(angulo));
		playSound(InsomnioSonidos.PESADILLA_CHILLIDO, 2.5f, 0.7f);
	}

	@Nullable
	public ServerPlayerEntity getCargado() {
		return getFirstPassenger() instanceof ServerPlayerEntity jugador ? jugador : null;
	}

	protected void tickCarga(int nivel) {
		ServerPlayerEntity cargado = getCargado();
		if (cargado == null) {
			volverAAcechar(nivel);
			return;
		}
		InsomnioConfig config = InsomnioConfig.get();
		ticksEstado++;
		progresoForcejeo = Math.max(0.0, progresoForcejeo - (nivel >= 3 ? config.vaciadoNivel3 : config.vaciadoNivel2));
		InsomnioRed.enviarForcejeo(cargado, (float) progresoForcejeo);
		double subida = nivel >= 3 ? config.velocidadSubidaNivel3 : config.velocidadSubidaNivel2;
		setVelocity(direccionHuida.multiply(config.velocidadAlejarse).add(0, subida, 0));
		orientarSegunVelocidad();

		if (ticksEstado % 40 == 0) {
			cargado.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false, false));
		}

		// Si algo le impide subir (techo, Nether), no hay caída posible: lo mata directamente.
		boolean atascada = false;
		if (ticksEstado % 20 == 0) {
			atascada = getY() - alturaControl < 0.5;
			alturaControl = getY();
		}
		boolean alturaAlcanzada = getY() - alturaInicioCarga >= config.alturaSoltar;
		if (atascada || alturaAlcanzada || ticksEstado >= config.tiempoMaximoCarga) {
			InsomnioRed.enviarForcejeo(cargado, -1f);
			rematar(cargado, atascada);
			volverAAcechar(nivel);
		}
	}

	/** Suelta al jugador para que muera de la caída, o lo mata directo si la caída no lo mataría. */
	protected void rematar(ServerPlayerEntity cargado, boolean atascada) {
		boolean sinCaida = atascada || getWorld().getDimension().hasCeiling() || caeEnAgua(cargado);
		if (sinCaida) {
			cargado.damage(MuertePorPesadilla.fuente(getWorld(), this), Float.MAX_VALUE);
			removeAllPassengers();
			return;
		}
		removeAllPassengers();
		MuertePorPesadilla.marcarSoltado(cargado, this);
		cargado.setVelocity(getVelocity().multiply(0.5, 0, 0.5).add(0, -0.5, 0));
		cargado.velocityModified = true;
		playSound(InsomnioSonidos.PESADILLA_CHILLIDO, 2.5f, 0.6f);
	}

	private boolean caeEnAgua(ServerPlayerEntity cargado) {
		Vec3d desde = cargado.getPos();
		HitResult golpe = getWorld().raycast(new RaycastContext(desde, desde.add(0, -(desde.y - getWorld().getBottomY()), 0),
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, cargado));
		return golpe instanceof BlockHitResult bloque && golpe.getType() != HitResult.Type.MISS
				&& !getWorld().getFluidState(bloque.getBlockPos()).isEmpty();
	}

	/** Suelta al jugador sin intención de matarlo (huida, muerte, desvanecerse): con Caída Lenta para que no muera. */
	public void soltarConCaidaLenta(int ticks) {
		ServerPlayerEntity cargado = getCargado();
		if (cargado != null) {
			InsomnioRed.enviarForcejeo(cargado, -1f);
			removeAllPassengers();
			MuertePorPesadilla.protegerCaida(cargado, ticks);
		}
	}

	@Override
	protected boolean canAddPassenger(Entity pasajero) {
		return permitirMontura && pasajero instanceof PlayerEntity && getPassengerList().isEmpty();
	}

	@Override
	protected void updatePassengerPosition(Entity pasajero, PositionUpdater actualizador) {
		// Cuelga de las garras, bajo el cuerpo.
		actualizador.accept(pasajero, getX(), getY() - pasajero.getHeight() + 0.25, getZ());
	}

	@Override
	public Vec3d updatePassengerForDismount(LivingEntity pasajero) {
		// Al soltarlo cae desde donde está, sin teletransportarlo encima de la pesadilla.
		return pasajero.getPos();
	}

	@Override
	public void onDeath(DamageSource fuente) {
		soltarConCaidaLenta(100);
		super.onDeath(fuente);
	}

	/** Vuela en círculos alrededor del soñador, a distancia y por encima de él. */
	protected void acechar(PlayerEntity jugador, int nivel) {
		double radio = InsomnioConfig.get().radioAcecho(nivel);
		double velocidad = velocidad(nivel);
		anguloCirculo += sentidoCirculo * (float) (velocidad / radio);
		double altura = alturaLibreSobre(jugador, alturaCirculo);
		Vec3d destino = jugador.getPos().add(
				Math.cos(anguloCirculo) * radio,
				altura + Math.sin(age * 0.05) * 1.5,
				Math.sin(anguloCirculo) * radio);

		if (LuzSegura.esSegura(getWorld(), getPos())) {
			// Dentro de la luz: huye hacia afuera y hacia arriba, lejos del jugador.
			Vec3d afuera = getPos().subtract(jugador.getPos()).multiply(1, 0, 1);
			afuera = afuera.lengthSquared() < 1.0E-4 ? new Vec3d(1, 0, 0) : afuera.normalize();
			volarHacia(getPos().add(afuera.multiply(8)).add(0, 3, 0), velocidad * 1.5, 0.3);
			return;
		}
		if (LuzSegura.esSegura(getWorld(), destino)) {
			// El círculo pasa por una zona iluminada: lo abre hasta que el punto quede a oscuras.
			for (int i = 0; i < 4 && LuzSegura.esSegura(getWorld(), destino); i++) {
				Vec3d desdeJugador = destino.subtract(jugador.getPos());
				destino = jugador.getPos().add(desdeJugador.multiply(1.5, 1, 1.5));
			}
		}
		volarHacia(destino, velocidad, 0.08);
	}

	/** Limita la altura de vuelo al techo que haya sobre el jugador (cuevas). */
	protected double alturaLibreSobre(PlayerEntity jugador, double deseada) {
		Vec3d ojos = jugador.getEyePos();
		HitResult golpe = getWorld().raycast(new RaycastContext(ojos, ojos.add(0, deseada, 0),
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, jugador));
		if (golpe.getType() == HitResult.Type.MISS) {
			return deseada;
		}
		return Math.max(1.0, golpe.getPos().y - ojos.y - 2.0);
	}

	protected boolean expuestaAlSol() {
		World mundo = getWorld();
		return mundo.isDay() && mundo.isSkyVisible(getBlockPos());
	}

	/** Se deshace en humo con un sonido; no suelta botín. */
	public void desvanecer() {
		soltarConCaidaLenta(100);
		if (getWorld() instanceof ServerWorld mundo) {
			mundo.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getBodyY(0.5), getZ(), 30, 0.6, 0.4, 0.6, 0.02);
			mundo.spawnParticles(ParticleTypes.SQUID_INK, getX(), getBodyY(0.5), getZ(), 12, 0.5, 0.3, 0.5, 0.05);
			playSound(InsomnioSonidos.PESADILLA_DESVANECER, 1.2f, 0.8f);
		}
		discard();
	}

	public void anunciarAparicion() {
		if (getWorld() instanceof ServerWorld mundo) {
			mundo.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getBodyY(0.5), getZ(), 25, 0.6, 0.4, 0.6, 0.01);
			playSound(InsomnioSonidos.PESADILLA_APARECER, 1.5f, 0.7f);
		}
	}

	// --- Animación de cliente ---

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) {
			tickAnimacion();
		}
	}

	private void tickAnimacion() {
		aleteoPrevio = aleteo;
		pitchVueloPrevio = pitchVuelo;
		rollVueloPrevio = rollVuelo;
		colaYawPrevio = colaYaw;

		double dy = getY() - prevY;
		boolean esfuerzo = dy > 0.02 || getEstado() == Estado.CARGAR || getEstado() == Estado.ATURDIDA;
		float objetivoAleteo = esfuerzo ? 5f : (dy < -0.05 ? 0f : 2.5f);
		aleteo = MathHelper.stepTowards(aleteo, objetivoAleteo, 0.5f);

		pitchVuelo = MathHelper.stepTowards(pitchVuelo, MathHelper.clamp((float) dy, -1f, 1f) * -MathHelper.DEGREES_PER_RADIAN, 10f);

		float giro = MathHelper.wrapDegrees(prevYaw - getYaw());
		if (giro > 1f) {
			rollVuelo += 10f;
		} else if (giro < -1f) {
			rollVuelo -= 10f;
		} else {
			rollVuelo = rollVuelo > 0 ? Math.max(rollVuelo - 5f, 0f) : Math.min(rollVuelo + 5f, 0f);
		}
		rollVuelo = MathHelper.clamp(rollVuelo, -60f, 60f);

		colaYaw = MathHelper.stepUnwrappedAngleTowards(colaYaw, bodyYaw, 8f);
	}

	// --- Sonidos ---

	@Override
	protected SoundEvent getAmbientSound() {
		return InsomnioSonidos.PESADILLA_AMBIENTE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fuente) {
		return InsomnioSonidos.PESADILLA_HERIDA;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return InsomnioSonidos.PESADILLA_MUERTE;
	}

	@Override
	public int getMinAmbientSoundDelay() {
		return 160;
	}

	// --- NBT ---

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		if (sonador != null) {
			nbt.putUuid("Sonador", sonador);
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		sonador = nbt.containsUuid("Sonador") ? nbt.getUuid("Sonador") : null;
	}
}
