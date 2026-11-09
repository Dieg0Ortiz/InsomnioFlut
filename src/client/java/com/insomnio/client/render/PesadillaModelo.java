package com.insomnio.client.render;

import com.insomnio.Insomnio;
import com.insomnio.entidad.PesadillaEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.util.List;

/**
 * Modelo de la pesadilla: port a {@link ModelPart} vanilla de {@code SubterranodonModel} de Alex's Caves
 * (Alexthe668 y Noonyeyz, GPL-3.0/LGPL-3.0), con la misma geometría y las mismas animaciones de vuelo.
 * Modificado el 2026-11-09 para no depender de Citadel ni de Alex's Caves. Las animaciones de suelo, sentarse,
 * bailar y enterrar huevos del original no se incluyen porque la pesadilla siempre vuela.
 */
public class PesadillaModelo extends EntityModel<PesadillaEntity> {
	public static final EntityModelLayer CAPA = new EntityModelLayer(Insomnio.id("pesadilla"), "main");
	private static final float GRADOS = 180f / (float) Math.PI;

	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart lwing;
	private final ModelPart lhand;
	private final ModelPart lwingTip;
	private final ModelPart rwing;
	private final ModelPart rhand;
	private final ModelPart rwingTip;
	private final ModelPart lleg;
	private final ModelPart ltalon;
	private final ModelPart rleg;
	private final ModelPart rtalon;
	private final ModelPart tail;
	private final ModelPart tailTip;
	private final List<ModelPart> partes;

	/** Opacidad del frame actual: parpadeo espectral. */
	private float opacidad = 1f;

	public PesadillaModelo(ModelPart raiz) {
		body = raiz.getChild("body");
		neck = body.getChild("neck");
		head = neck.getChild("head");
		jaw = head.getChild("jaw");
		lwing = body.getChild("lwing");
		lhand = lwing.getChild("lhand");
		lwingTip = lwing.getChild("lwingTip");
		rwing = body.getChild("rwing");
		rhand = rwing.getChild("rhand");
		rwingTip = rwing.getChild("rwingTip");
		lleg = body.getChild("lleg");
		ltalon = lleg.getChild("ltalon");
		rleg = body.getChild("rleg");
		rtalon = rleg.getChild("rtalon");
		tail = body.getChild("tail");
		tailTip = tail.getChild("tailTip");
		partes = List.of(body, neck, head, jaw, lwing, lhand, lwingTip, rwing, rhand, rwingTip, lleg, ltalon, rleg, rtalon, tail, tailTip);
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData datos = new ModelData();
		ModelPartData raiz = datos.getRoot();
		ModelPartData body = raiz.addChild("body", ModelPartBuilder.create()
				.uv(0, 46).cuboid(-5f, -5f, -7f, 10f, 10f, 14f, Dilation.NONE), ModelTransform.pivot(0f, 19f, -1f));
		ModelPartData neck = body.addChild("neck", ModelPartBuilder.create()
				.uv(74, 27).cuboid(-2f, -1f, -8.5f, 4f, 5f, 8f, Dilation.NONE), ModelTransform.pivot(0f, -4f, -6.5f));
		ModelPartData head = neck.addChild("head", ModelPartBuilder.create()
				.uv(48, 46).cuboid(0f, -15f, -13f, 0f, 12f, 19f, Dilation.NONE)
				.uv(0, 79).cuboid(-3f, -6f, -8f, 6f, 7f, 9f, Dilation.NONE)
				.uv(74, 10).cuboid(-1f, -3f, -22f, 2f, 3f, 14f, Dilation.NONE)
				.uv(51, 78).cuboid(-2f, -7f, -32f, 4f, 9f, 10f, Dilation.NONE), ModelTransform.pivot(0f, 1f, -5.5f));
		head.addChild("jaw", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-1.5f, -3f, -23.5f, 3f, 8f, 9f, Dilation.NONE)
				.uv(71, 62).cuboid(-0.5f, -1f, -15f, 1f, 3f, 15f, Dilation.NONE), ModelTransform.pivot(0f, -1f, -8f));

		ModelPartData lwing = body.addChild("lwing", ModelPartBuilder.create()
				.uv(12, 36).cuboid(0.5f, 0.5f, 2f, 26f, 0f, 10f, Dilation.NONE)
				.uv(72, 42).cuboid(0.5f, -1f, -2f, 26f, 3f, 4f, Dilation.NONE), ModelTransform.pivot(4.5f, -3f, -5f));
		lwing.addChild("lhand", ModelPartBuilder.create()
				.uv(30, 87).cuboid(-1.5f, 0f, -4f, 3f, 3f, 4f, Dilation.NONE), ModelTransform.pivot(25f, 0.5f, -2f));
		lwing.addChild("lwingTip", ModelPartBuilder.create()
				.uv(0, 0).cuboid(0f, 0f, 1f, 26f, 0f, 24f, Dilation.NONE)
				.uv(72, 49).cuboid(0f, -1f, -1f, 26f, 2f, 2f, Dilation.NONE), ModelTransform.pivot(26.5f, 0.5f, -1f));

		ModelPartData rwing = body.addChild("rwing", ModelPartBuilder.create().mirrored()
				.uv(12, 36).cuboid(-26.5f, 0.5f, 2f, 26f, 0f, 10f, Dilation.NONE)
				.uv(72, 42).cuboid(-26.5f, -1f, -2f, 26f, 3f, 4f, Dilation.NONE), ModelTransform.pivot(-4.5f, -3f, -5f));
		rwing.addChild("rhand", ModelPartBuilder.create()
				.uv(30, 87).cuboid(-1.5f, -1.5f, -4f, 3f, 3f, 4f, Dilation.NONE), ModelTransform.pivot(-25f, 2f, -2f));
		rwing.addChild("rwingTip", ModelPartBuilder.create().mirrored()
				.uv(72, 49).cuboid(-26f, -1f, -1f, 26f, 2f, 2f, Dilation.NONE)
				.uv(0, 0).cuboid(-26f, 0f, 1f, 26f, 0f, 24f, Dilation.NONE), ModelTransform.pivot(-26.5f, 0.5f, -1f));

		ModelPartData lleg = body.addChild("lleg", ModelPartBuilder.create()
				.uv(25, 70).cuboid(-2f, 0f, -0.5f, 5f, 0f, 13f, Dilation.NONE), ModelTransform.pivot(2f, -2.5f, 6.5f));
		lleg.addChild("ltalon", ModelPartBuilder.create()
				.uv(98, 30).cuboid(-2.5f, 0f, 0f, 5f, 4f, 4f, Dilation.NONE), ModelTransform.pivot(0.5f, 0f, 12.5f));
		ModelPartData rleg = body.addChild("rleg", ModelPartBuilder.create().mirrored()
				.uv(25, 70).cuboid(-3f, 0f, -0.5f, 5f, 0f, 13f, Dilation.NONE), ModelTransform.pivot(-2f, -2.5f, 6.5f));
		rleg.addChild("rtalon", ModelPartBuilder.create().mirrored()
				.uv(98, 30).cuboid(-2.5f, 0f, 0f, 5f, 4f, 4f, Dilation.NONE), ModelTransform.pivot(-0.5f, 0f, 12.5f));

		ModelPartData tail = body.addChild("tail", ModelPartBuilder.create()
				.uv(41, 46).cuboid(-3f, 0f, -0.5f, 6f, 0f, 19f, Dilation.NONE), ModelTransform.pivot(0f, -3.5f, 6.5f));
		tail.addChild("tailTip", ModelPartBuilder.create()
				.uv(0, 51).cuboid(0f, -5f, 0f, 0f, 9f, 19f, Dilation.NONE)
				.uv(29, 46).cuboid(-3f, 0f, 0f, 6f, 0f, 19f, Dilation.NONE), ModelTransform.pivot(0f, 0f, 18.5f));
		return TexturedModelData.of(datos, 256, 256);
	}

	@Override
	public void setAngles(PesadillaEntity pesadilla, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		partes.forEach(ModelPart::resetTransform);
		float partialTick = animationProgress - pesadilla.age;
		// Los valores de la entidad van de 0 a 5, como en Alex's Caves (que los multiplica por 0,2).
		float flyProgress = 1f;
		float flapAmount = flyProgress * MathHelper.lerp(partialTick, pesadilla.aleteoPrevio, pesadilla.aleteo) * 0.2f;
		float glide = flyProgress * (1f - flapAmount);
		float hoverProgress = pesadilla.getEstado() == PesadillaEntity.Estado.ATURDIDA ? flyProgress : 0f;
		float rollAmount = MathHelper.lerp(partialTick, pesadilla.rollVueloPrevio, pesadilla.rollVuelo) / GRADOS * flyProgress;
		float pitchAmount = MathHelper.lerp(partialTick, pesadilla.pitchVueloPrevio, pesadilla.pitchVuelo) / GRADOS * (flyProgress - hoverProgress);
		float yaw = pesadilla.prevBodyYaw + (pesadilla.bodyYaw - pesadilla.prevBodyYaw) * partialTick;
		float tailYaw = MathHelper.wrapDegrees(MathHelper.lerp(partialTick, pesadilla.colaYawPrevio, pesadilla.colaYaw) - yaw) / GRADOS;

		animarVuelo(animationProgress, flyProgress, hoverProgress, glide, flapAmount, pesadilla.hasPassengers());
		swing(tail, 0.1f, 0.2f, false, 2f, 0f, animationProgress, 1f);
		swing(tailTip, 0.1f, 0.2f, false, 1f, 0f, animationProgress, 1f);
		bob(neck, 0.1f, 0.5f, animationProgress, 1f);
		faceTarget(headYaw, headPitch, head, neck);
		body.pitch += pitchAmount;
		body.roll += rollAmount;
		tail.yaw += tailYaw * 0.8f;
		tailTip.yaw += tailYaw * 0.2f;
		lleg.yaw += tailYaw * flyProgress * 0.4f;
		rleg.yaw += tailYaw * flyProgress * 0.4f;

		float parpadeo = 0.08f * MathHelper.sin(animationProgress * 0.3f) + 0.05f * MathHelper.sin(animationProgress * 1.7f);
		opacidad = MathHelper.clamp(0.82f + parpadeo, 0.6f, 1f);
	}

	private void animarVuelo(float age, float flyProgress, float hoverProgress, float glide, float flapAmount, boolean cargando) {
		head.pivotY += glide * 3f;
		neck.pivotY += glide * 1f;
		rotar(body, hoverProgress, -50, 0, 0);
		rotar(neck, hoverProgress, 30, 0, 0);
		rotar(head, hoverProgress, 30, 0, 0);
		rotar(lleg, hoverProgress, -40, 0, 0);
		rotar(rleg, hoverProgress, -40, 0, 0);
		rotar(ltalon, hoverProgress, -20, 0, 0);
		rotar(rtalon, hoverProgress, -20, 0, 0);
		neck.pivotY += glide * 1f;
		walk(lleg, 0.3f, 0.2f, false, 1f, -0.1f, age, flyProgress);
		walk(rleg, 0.3f, 0.2f, false, 1f, -0.1f, age, flyProgress);
		flap(rwing, 0.5f, 1f, false, 1f, -0.2f, age, flapAmount);
		flap(lwing, 0.5f, 1f, true, 1f, -0.2f, age, flapAmount);
		flap(rwingTip, 0.5f, 0.5f, false, 0f, -0.2f, age, flapAmount);
		flap(lwingTip, 0.5f, 0.5f, true, 0f, -0.2f, age, flapAmount);
		float bobVuelo = (float) (Math.cos(age * 0.5f) * 4f * flapAmount);
		body.pivotY -= bobVuelo;
		bob(neck, 0.5f, -1f, age, flapAmount);
		walk(neck, 0.5f, 0.1f, false, 1f, 0f, age, flyProgress);
		if (cargando) {
			walk(lleg, 0.3f, 0.2f, true, 1f, -0.1f, age, flyProgress);
			walk(rleg, 0.3f, 0.2f, true, 1f, -0.1f, age, flyProgress);
			rleg.pivotY += bobVuelo * 0.25f;
			rleg.pivotZ += bobVuelo * 0.25f;
			lleg.pivotY += bobVuelo * 0.25f;
			lleg.pivotZ += bobVuelo * 0.25f;
		}
		walk(rwing, 2f, 0.05f, false, 2f, 0.1f, age, glide);
		walk(lwing, 2f, 0.05f, false, 2f, 0.1f, age, glide);
	}

	// Equivalentes a los ayudantes de animación de Citadel (AdvancedModelBox/AdvancedEntityModel).

	private static void rotar(ModelPart parte, float progreso, float x, float y, float z) {
		parte.pitch += progreso * (float) Math.toRadians(x);
		parte.yaw += progreso * (float) Math.toRadians(y);
		parte.roll += progreso * (float) Math.toRadians(z);
	}

	private static float rotacion(float speed, float degree, boolean invert, float offset, float weight, float f, float f1) {
		float r = MathHelper.cos(f * speed + offset) * degree * f1 + weight * f1;
		return invert ? -r : r;
	}

	private static void walk(ModelPart p, float speed, float degree, boolean invert, float offset, float weight, float f, float f1) {
		p.pitch += rotacion(speed, degree, invert, offset, weight, f, f1);
	}

	private static void flap(ModelPart p, float speed, float degree, boolean invert, float offset, float weight, float f, float f1) {
		p.roll += rotacion(speed, degree, invert, offset, weight, f, f1);
	}

	private static void swing(ModelPart p, float speed, float degree, boolean invert, float offset, float weight, float f, float f1) {
		p.yaw += rotacion(speed, degree, invert, offset, weight, f, f1);
	}

	private static void bob(ModelPart p, float speed, float degree, float f, float f1) {
		p.pivotY += (float) (Math.sin(f * speed) * f1 * degree - f1 * degree);
	}

	private static void faceTarget(float yaw, float pitch, ModelPart... partes) {
		float yawParte = yaw / GRADOS / partes.length;
		float pitchParte = pitch / GRADOS / partes.length;
		for (ModelPart parte : partes) {
			parte.yaw += yawParte;
			parte.pitch += pitchParte;
		}
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int luz, int overlay, float rojo, float verde, float azul, float alfa) {
		renderCria(matrices, vertices, luz, overlay, rojo, verde, azul, alfa * opacidad);
	}

	/** Render de la capa emisiva sin el parpadeo de opacidad. */
	public void renderOpaco(MatrixStack matrices, VertexConsumer vertices, int luz, int overlay, float alfa) {
		renderCria(matrices, vertices, luz, overlay, 1f, 1f, 1f, alfa);
	}

	/**
	 * La pesadilla siempre se ha visto como la cría del Subterranodon (el modelo de AC quedaba marcado como cría):
	 * al 35 % y con la cabeza 1,5 veces más grande, igual que en el render de cría del original.
	 */
	private void renderCria(MatrixStack matrices, VertexConsumer vertices, int luz, int overlay, float rojo, float verde, float azul, float alfa) {
		head.xScale = head.yScale = head.zScale = 1.5f;
		matrices.push();
		matrices.scale(0.35f, 0.35f, 0.35f);
		matrices.translate(0.0, 2.75, 0.125);
		body.render(matrices, vertices, luz, overlay, rojo, verde, azul, alfa);
		matrices.pop();
		head.xScale = head.yScale = head.zScale = 1f;
	}
}
