import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

/**
 * Genera las texturas propias del mod (pixel art definido en código, sin assets de terceros).
 * Uso: java tools/GenerarTexturas.java   (desde la raíz del proyecto)
 */
public class GenerarTexturas {
	static final String ASSETS = "src/main/resources/assets/insomnio/";
	static final String CLIENT_ASSETS = "src/client/resources/assets/insomnio/";

	public static void main(String[] args) throws Exception {
		icono();
		hud();
		objetos();
	}

	static void objetos() throws Exception {
		// k contorno, c cadena, g/G oro, y/Y/o luz, p/q vidrio apagado
		Map<Character, Integer> farol = Map.of(
				'k', 0xFF241B2E, 'c', 0xFF6A6A7A, 'g', 0xFFB08A2E, 'G', 0xFFF2D27A,
				'y', 0xFFFFF7C8, 'Y', 0xFFFFD25A, 'o', 0xFFFF9A3A, 'p', 0xFF3A3550, 'q', 0xFF262238);
		String[] farolEncendido = {
				"................",
				".......kk.......",
				"......kcck......",
				".......kk.......",
				".....kkkkkk.....",
				"....kGGGGGGk....",
				"....kgkkkkgk....",
				"....kgYyyYgk....",
				"....kgyyyygk....",
				"....kgyooygk....",
				"....kgYyyYgk....",
				"....kgkkkkgk....",
				"....kGGGGGGk....",
				".....kkkkkk.....",
				"................",
				"................"};
		escribir(pixelArt(farolEncendido, farol), ASSETS + "textures/item/farol_vigilia.png");
		String[] farolApagado = new String[farolEncendido.length];
		for (int i = 0; i < farolEncendido.length; i++) {
			farolApagado[i] = farolEncendido[i].replace('y', 'p').replace('Y', 'q').replace('o', 'q');
		}
		escribir(pixelArt(farolApagado, farol), ASSETS + "textures/item/farol_vigilia_apagado.png");

		// Pluma Onírica: violeta con raquis claro y punta roja
		Map<Character, Integer> pluma = Map.of(
				'k', 0xFF1A0F2E, 'v', 0xFF5B3A8E, 'V', 0xFF8E6BD0, 'w', 0xFFE6DDF2, 'r', 0xFFC0203A, 'R', 0xFFFF4060);
		escribir(pixelArt(new String[]{
				"................",
				"...........kk...",
				"..........kRRk..",
				".........kVrRk..",
				"........kVVwrk..",
				".......kVVwVvk..",
				"......kVVwVvk...",
				".....kVVwVvk....",
				"....kVVwVvk.....",
				"...kvVwVvk......",
				"...kvwVvk.......",
				"...kwvvk........",
				"..kwkkk.........",
				".kwk............",
				".kk.............",
				"................"}, pluma), ASSETS + "textures/item/pluma_onirica.png");

		// Té de Valeriana: botella con infusión ámbar y una flor
		Map<Character, Integer> te = Map.of(
				'k', 0xFF2A2030, 'b', 0xFFBFD8E8, 'B', 0xFFEAF4FA, 't', 0xFFB8862E, 'T', 0xFFE0B04A,
				'f', 0xFFF2E6FF, 'F', 0xFFC9A6F0, 'l', 0xFF5E8C3A, 'c', 0xFF8A6A4A);
		escribir(pixelArt(new String[]{
				"................",
				"......kkkk......",
				"......kcck......",
				".......kk..fF...",
				"......kbbk.Ff...",
				"......kbBk..l...",
				".....kbbbBk.l...",
				"....kbbbbbBkl...",
				"....kTTTTTTk....",
				"....kTtTTtTk....",
				"....ktTTtTTk....",
				"....kTtTTtTk....",
				"....kttTTttk....",
				".....kkkkkk.....",
				"................",
				"................"}, te), ASSETS + "textures/item/te_valeriana.png");

		// Atrapasueños: aro de madera, red de cuerda, cuentas y plumas colgantes
		Map<Character, Integer> atrapa = Map.of(
				'm', 0xFF6B4A2B, 'M', 0xFF8E6A3E, 's', 0xFFE8E0D0, 'a', 0xFF7AC0E0, 'v', 0xFF5B3A8E,
				'V', 0xFF8E6BD0, 'r', 0xFFC0203A);
		escribir(pixelArt(new String[]{
				".......ss.......",
				".....MmmmmM.....",
				"....m.s.s..m....",
				"...m..s.s...m...",
				"...m.sssss..m...",
				"...ms..a..s.m...",
				"...m.sssss..m...",
				"....m.s.s..m....",
				".....MmmmmM.....",
				"....s...s...s...",
				"....s...a...s...",
				"....V...s...V...",
				"...VvV.VvV.VvV..",
				"...VvV.VrV.VvV..",
				"....v...v...v...",
				"................"}, atrapa), ASSETS + "textures/block/atrapasuenos.png");
	}

	static void hud() throws Exception {
		// Paleta común: k contorno, w esclerótica, g gris, r rojo, R rojo brillante, o naranja, p pupila, v vena
		Map<Character, Integer> pal = Map.of(
				'k', 0xFF120A1C, 'w', 0xFFE8E2EE, 'g', 0xFF6F6880, 'r', 0xFFA0102A, 'R', 0xFFFF3030,
				'o', 0xFFE07A20, 'p', 0xFF050005, 'v', 0xFFD04050, 's', 0xFF3A2F4A, 'y', 0xFFFFD040);
		String[][] ojos = {
				{ // 0: cerrado, tranquilo
						"................",
						"................",
						"................",
						"................",
						"................",
						"................",
						"..kk........kk..",
						"...kkkkkkkkkk...",
						"....k.k..k.k....",
						"....k.k..k.k....",
						"................",
						"................",
						"................",
						"................",
						"................",
						"................"},
				{ // 1: entreabierto
						"................",
						"................",
						"................",
						"................",
						"................",
						"....kkkkkkkk....",
						"..kkssssssssk...",
						".kwwwwgggwwwwk..",
						".kwwwggpggwwwk..",
						"..kkwwgggwwkk...",
						"....kkkkkkk.....",
						"................",
						"................",
						"................",
						"................",
						"................"},
				{ // 2: abierto, venas
						"................",
						"................",
						"................",
						".....kkkkkk.....",
						"...kkwwwwwwkk...",
						"..kwwvwooowwwk..",
						".kwwwwooooovwwk.",
						".kwvwoopppoowwk.",
						".kwwwoopppoovwk.",
						".kwwwwooooovwwk.",
						"..kwwvwooowwwk..",
						"...kkwwwwwwkk...",
						".....kkkkkk.....",
						"................",
						"................",
						"................"},
				{ // 3: desorbitado, rojo
						"................",
						"................",
						"....kkkkkkkk....",
						"..kkvvwwwwvvkk..",
						".kvwwvRRRRwvwvk.",
						".kwvwRRyyRRwwvk.",
						"kwwvRRRppRRRvwwk",
						"kvwRRyRppRyRRwvk",
						"kwvRRRRppRRRRvwk",
						"kwwvRRRppRRRvwwk",
						".kvwRRyyyyRRwvk.",
						".kwvwRRRRRRwvwk.",
						"..kkvvwwwwvvkk..",
						"....kkkkkkkk....",
						"................",
						"................"},
		};
		for (int i = 0; i < ojos.length; i++) {
			escribir(pixelArt(ojos[i], pal), ASSETS + "textures/gui/ojo_" + i + ".png");
		}

		// Viñeta: negro con alfa creciente hacia los bordes (se estira a toda la pantalla).
		int s = 256;
		BufferedImage vin = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < s; y++) {
			for (int x = 0; x < s; x++) {
				double dx = (x + 0.5) / s * 2 - 1, dy = (y + 0.5) / s * 2 - 1;
				double r = Math.sqrt(dx * dx * 0.9 + dy * dy * 1.1);
				double a = Math.pow(Math.max(0, Math.min(1, (r - 0.45) / 0.85)), 1.6);
				int alfa = (int) Math.round(a * 255);
				vin.setRGB(x, y, (alfa << 24) | 0x05000A);
			}
		}
		escribir(vin, ASSETS + "textures/gui/vinieta.png");
	}

	static void icono() throws Exception {
		int s = 128;
		BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < s; y++) {
			for (int x = 0; x < s; x++) {
				double dx = (x - s / 2.0 + 0.5) / (s / 2.0), dy = (y - s / 2.0 + 0.5) / (s / 2.0);
				double r = Math.sqrt(dx * dx + dy * dy);
				// fondo: noche violeta con viñeta
				int bg = mezcla(0xFF1A0F2E, 0xFF05030A, Math.min(1, r));
				int c = bg;
				// ojo: almendra
				double ojo = Math.abs(dy) - 0.42 * (1 - dx * dx);
				if (ojo < 0 && Math.abs(dx) < 1) {
					c = 0xFFD8D0E0;
					double ir = Math.sqrt(dx * dx + dy * dy);
					if (ir < 0.36) c = mezcla(0xFFFF2A2A, 0xFF5A0010, ir / 0.36);
					if (Math.abs(dx) < 0.07 && Math.abs(dy) < 0.30) c = 0xFF050005; // pupila de reptil
					// venas rojas
					if (ir > 0.4 && ((int) (Math.atan2(dy, dx) * 9 + ir * 13) % 5 == 0)) c = mezcla(c, 0xFFB01020, 0.6);
				} else if (ojo < 0.05 && Math.abs(dx) < 1.02) {
					c = 0xFF000000;
				}
				img.setRGB(x, y, c);
			}
		}
		escribir(img, ASSETS + "icon.png");
	}

	static int mezcla(int a, int b, double t) {
		t = Math.max(0, Math.min(1, t));
		int r = 0;
		for (int sh = 0; sh <= 24; sh += 8) {
			int ca = (a >>> sh) & 0xFF, cb = (b >>> sh) & 0xFF;
			r |= ((int) Math.round(ca + (cb - ca) * t) & 0xFF) << sh;
		}
		return r;
	}

	/** Pixel art a partir de filas de caracteres y una paleta ('.' = transparente). */
	static BufferedImage pixelArt(String[] filas, Map<Character, Integer> paleta) {
		BufferedImage img = new BufferedImage(filas[0].length(), filas.length, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < filas.length; y++) {
			for (int x = 0; x < filas[y].length(); x++) {
				char ch = filas[y].charAt(x);
				img.setRGB(x, y, ch == '.' ? 0 : paleta.get(ch));
			}
		}
		return img;
	}

	static void escribir(BufferedImage img, String ruta) throws Exception {
		File f = new File(ruta);
		f.getParentFile().mkdirs();
		ImageIO.write(img, "png", f);
		System.out.println("  " + ruta);
	}
}
