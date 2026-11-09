package com.insomnio.client.render;

import com.insomnio.Insomnio;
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

/**
 * Renderiza la pesadilla translúcida y con una capa emisiva. Las texturas son archivos normales del mod, así que un
 * resource pack puede reemplazarlas.
 */
public class PesadillaRenderer extends MobEntityRenderer<PesadillaEntity, PesadillaModelo> {
	private static final Identifier TEXTURA = Insomnio.id("textures/entity/pesadilla.png");
	private static final Identifier TEXTURA_EMISIVA = Insomnio.id("textures/entity/pesadilla_emisiva.png");
	private static final float ESCALA = 1.15f;

	public PesadillaRenderer(EntityRendererFactory.Context contexto) {
		super(contexto, new PesadillaModelo(contexto.getPart(PesadillaModelo.CAPA)), 0f);
		addFeature(new CapaEmisiva(this));
	}

	@Override
	public Identifier getTexture(PesadillaEntity pesadilla) {
		return TEXTURA;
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
			if (pesadilla.isInvisible()) {
				return;
			}
			getContextModel().renderOpaco(matrices, proveedor.getBuffer(RenderLayer.getEyes(TEXTURA_EMISIVA)),
					0xF000F0, OverlayTexture.DEFAULT_UV, 1f);
		}
	}
}
