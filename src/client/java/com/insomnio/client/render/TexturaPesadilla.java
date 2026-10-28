package com.insomnio.client.render;

import com.insomnio.Insomnio;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.Optional;

/**
 * Textura espectral de la pesadilla, generada en el cliente al recargar recursos.
 * <p>
 * No se copia ni se redistribuye la textura de Alex's Caves: solo se lee su mapa UV para conocer la silueta (alfa)
 * y la luminancia de cada píxel, y se pinta encima con nuestra paleta. Si un resource pack trae
 * {@code insomnio:textures/entity/pesadilla.png} (y opcionalmente {@code pesadilla_emisiva.png}), se usan esas.
 */
public final class TexturaPesadilla implements SimpleSynchronousResourceReloadListener {
	private static final Identifier ORIGEN_UV = new Identifier("alexscaves", "textures/entity/subterranodon.png");
	private static final Identifier PROPIA = Insomnio.id("textures/entity/pesadilla.png");
	private static final Identifier PROPIA_EMISIVA = Insomnio.id("textures/entity/pesadilla_emisiva.png");
	private static final Identifier GENERADA = Insomnio.id("generada/pesadilla");
	private static final Identifier GENERADA_EMISIVA = Insomnio.id("generada/pesadilla_emisiva");

	/** Paleta propia: de negro violáceo a lavanda pálida. */
	private static final int[] PALETA = {0x07040D, 0x150B26, 0x2A1748, 0x45286E, 0x6B4B9A, 0xA796D0};

	private static Identifier base = PROPIA;
	private static Identifier emisiva = PROPIA_EMISIVA;

	public static void registrar() {
		ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new TexturaPesadilla());
	}

	public static Identifier base() {
		return base;
	}

	public static Identifier emisiva() {
		return emisiva;
	}

	@Override
	public Identifier getFabricId() {
		return Insomnio.id("textura_pesadilla");
	}

	@Override
	public void reload(ResourceManager recursos) {
		if (recursos.getResource(PROPIA).isPresent()) {
			base = PROPIA;
			emisiva = recursos.getResource(PROPIA_EMISIVA).isPresent() ? PROPIA_EMISIVA : null;
			return;
		}
		Optional<Resource> origen = recursos.getResource(ORIGEN_UV);
		if (origen.isEmpty()) {
			Insomnio.LOGGER.error("No se encontró {}; ¿está instalado Alex's Caves?", ORIGEN_UV);
			base = ORIGEN_UV;
			emisiva = null;
			return;
		}
		try (InputStream entrada = origen.get().getInputStream(); NativeImage uv = NativeImage.read(entrada)) {
			int ancho = uv.getWidth(), alto = uv.getHeight();
			NativeImage cuerpo = new NativeImage(ancho, alto, true);
			NativeImage brillo = new NativeImage(ancho, alto, true);
			for (int y = 0; y < alto; y++) {
				for (int x = 0; x < ancho; x++) {
					int abgr = uv.getColor(x, y);
					int alfa = (abgr >>> 24) & 0xFF;
					if (alfa == 0) {
						cuerpo.setColor(x, y, 0);
						brillo.setColor(x, y, 0);
						continue;
					}
					float luminancia = luminancia(abgr);
					float ruido = ruido(x, y);
					cuerpo.setColor(x, y, abgr(alfa, colorPaleta(luminancia * 0.85f + ruido * 0.15f)));

					// Capa emisiva: solo los píxeles casi blancos del mapa (detalles pequeños como ojos y dientes)
					// brillan en rojo, y unas vetas dispersas en violeta.
					int emisivo = 0;
					if (casiBlanco(abgr)) {
						emisivo = abgr(255, 0xFF2840);
					} else if (ruido > 0.988f) {
						emisivo = abgr(200, 0x9A6BFF);
					}
					brillo.setColor(x, y, emisivo);
				}
			}
			var texturas = MinecraftClient.getInstance().getTextureManager();
			texturas.registerTexture(GENERADA, new NativeImageBackedTexture(cuerpo));
			texturas.registerTexture(GENERADA_EMISIVA, new NativeImageBackedTexture(brillo));
			base = GENERADA;
			emisiva = GENERADA_EMISIVA;
		} catch (Exception e) {
			Insomnio.LOGGER.error("No se pudo generar la textura de la pesadilla", e);
			base = ORIGEN_UV;
			emisiva = null;
		}
	}

	private static float luminancia(int abgr) {
		int r = abgr & 0xFF, g = (abgr >> 8) & 0xFF, b = (abgr >> 16) & 0xFF;
		return (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
	}

	private static boolean casiBlanco(int abgr) {
		return (abgr & 0xFF) > 240 && ((abgr >> 8) & 0xFF) > 240 && ((abgr >> 16) & 0xFF) > 240;
	}

	/** Ruido determinista por píxel (0-1), para que la textura no quede plana. */
	private static float ruido(int x, int y) {
		int h = x * 374761393 + y * 668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		h ^= h >>> 16;
		return (h & 0xFFFF) / 65535f;
	}

	private static int colorPaleta(float t) {
		t = Math.max(0f, Math.min(1f, t));
		float pos = t * (PALETA.length - 1);
		int i = Math.min((int) pos, PALETA.length - 2);
		float f = pos - i;
		int a = PALETA[i], b = PALETA[i + 1];
		int r = Math.round(((a >> 16) & 0xFF) * (1 - f) + ((b >> 16) & 0xFF) * f);
		int g = Math.round(((a >> 8) & 0xFF) * (1 - f) + ((b >> 8) & 0xFF) * f);
		int bl = Math.round((a & 0xFF) * (1 - f) + (b & 0xFF) * f);
		return (r << 16) | (g << 8) | bl;
	}

	/** NativeImage guarda los píxeles como ABGR. */
	private static int abgr(int alfa, int rgb) {
		int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
		return (alfa << 24) | (b << 16) | (g << 8) | r;
	}
}
