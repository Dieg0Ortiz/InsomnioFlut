package com.insomnio.client.render;

import com.insomnio.entidad.PesadillaEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/** Renderiza la pesadilla con el modelo del Subterranodon, translúcida y con una capa emisiva. */
public class PesadillaRenderer extends MobEntityRenderer<PesadillaEntity, PesadillaModelo> {
	private static final float ESCALA = 1.15f;

	public PesadillaRenderer(EntityRendererFactory.Context contexto) {
		super(contexto, new PesadillaModelo(), 0f);
		addFeature(new CapaEmisiva(this));
	}

	@Override
	public Identifier getTexture(PesadillaEntity pesadilla) {
		return TexturaPesadilla.base();
	}

	@Override
	protected void scale(PesadillaEntity pesadilla, MatrixStack matrices, float tickDelta) {
		matrices.scale(ESCALA, ESCALA, ESCALA);
	}

	@Nullable
	@Override
	protected RenderLayer getRenderLayer(PesadillaEntity pesadilla, boolean visible, boolean translucida, boolean contorno) {
		if (!visible && !translucida && !contorno) {
			return null;
		}
		return contorno ? RenderLayer.getOutline(getTexture(pesadilla)) : RenderLayer.getEntityTranslucent(getTexture(pesadilla));
	}

	/** Ojos y vetas que brillan en la oscuridad (como los ojos de la araña o del enderman). */
	private static class CapaEmisiva extends FeatureRenderer<PesadillaEntity, PesadillaModelo> {
		CapaEmisiva(FeatureRendererContext<PesadillaEntity, PesadillaModelo> contexto) {
			super(contexto);
		}

		@Override
		public void render(MatrixStack matrices, VertexConsumerProvider proveedor, int luz, PesadillaEntity pesadilla,
				float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
			Identifier textura = TexturaPesadilla.emisiva();
			if (textura == null || pesadilla.isInvisible()) {
				return;
			}
			getContextModel().renderOpaco(matrices, proveedor.getBuffer(RenderLayer.getEyes(textura)),
					0xF000F0, OverlayTexture.DEFAULT_UV, 1f);
		}
	}
}
