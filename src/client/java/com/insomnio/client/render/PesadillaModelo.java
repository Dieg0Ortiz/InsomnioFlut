package com.insomnio.client.render;

import com.github.alexmodguy.alexscaves.client.model.SubterranodonModel;
import com.insomnio.entidad.PesadillaEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** Envuelve el SubterranodonModel de Alex's Caves para usarlo con nuestra entidad. */
public class PesadillaModelo extends EntityModel<PesadillaEntity> {
	private final SubterranodonModel base = new SubterranodonModel();
	/** Opacidad del frame actual: parpadeo espectral. */
	private float opacidad = 1f;

	@Override
	public void setAngles(PesadillaEntity pesadilla, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		base.setupAnim(MarionetaSubterranodon.preparar(pesadilla), limbAngle, limbDistance, animationProgress, headYaw, headPitch);
		float parpadeo = 0.08f * MathHelper.sin(animationProgress * 0.3f) + 0.05f * MathHelper.sin(animationProgress * 1.7f);
		opacidad = MathHelper.clamp(0.82f + parpadeo, 0.6f, 1f);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int luz, int overlay, float rojo, float verde, float azul, float alfa) {
		base.render(matrices, vertices, luz, overlay, rojo, verde, azul, alfa * opacidad);
	}

	/** Render de la capa emisiva sin el parpadeo de opacidad. */
	public void renderOpaco(MatrixStack matrices, VertexConsumer vertices, int luz, int overlay, float alfa) {
		base.render(matrices, vertices, luz, overlay, 1f, 1f, 1f, alfa);
	}
}
