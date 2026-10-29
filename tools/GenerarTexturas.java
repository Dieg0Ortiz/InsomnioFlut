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
		farol();
		pluma();
		te();
		atrapasuenos();
	}

	/** Metal violáceo del farol: K contorno, d oscuro, m medio, l claro, h brillo; a/A amatista. */
	static final Map<Character, Integer> METAL = Map.of(
			'K', 0xFF1C1828, 'd', 0xFF2C2740, 'm', 0xFF3F3A58, 'l', 0xFF5A5478, 'h', 0xFF7E77A3,
			'a', 0xFF8E62D9, 'A', 0xFFD3B5FF);
	/** Llama de vigilia (1 = núcleo blanco ... 5 = borde naranja). */
	static final int[] LLAMA = {0xFFFFFFF4, 0xFFFFF3B8, 0xFFFFD97A, 0xFFF2AE55, 0xFFD98A4A};
	/** Llama tenue: queda poco combustible. */
	static final int[] LLAMA_TENUE = {0xFFE8C98A, 0xFFD4A45E, 0xFFB07A48, 0xFF84553E, 0xFF5E3C38};
	/** Vidrio apagado: violeta oscuro con un reflejo en '2'. */
	static final int[] VIDRIO = {0xFF4A4266, 0xFF3E375A, 0xFF332D4B, 0xFF2B2640, 0xFF241F36};

	static Map<Character, Integer> paletaFarol(int[] vidrio) {
		Map<Character, Integer> p = new java.util.HashMap<>(METAL);
		for (int i = 0; i < 5; i++) {
			p.put((char) ('1' + i), vidrio[i]);
		}
		return p;
	}

	static void farol() throws Exception {
		String[] icono = {
				".......KK.......",
				"......Kl.K......",
				"......K..K......",
				".......KK.......",
				"......KhmK......",
				"....KKhlmdKK....",
				"...KhlaAammdK...",
				"...KdmmmmmddK...",
				"...Kh544445dK...",
				"...Kl432234mK...",
				"...Kh321123dK...",
				"...Kh321123dK...",
				"...Kl432234mK...",
				"...Kh544445dK...",
				"...KhllmmmddK...",
				"....KKKKKKKK...."};
		escribir(pixelArt(icono, paletaFarol(LLAMA)), ASSETS + "textures/item/farol_vigilia.png");
		escribir(pixelArt(icono, paletaFarol(VIDRIO)), ASSETS + "textures/item/farol_vigilia_apagado.png");
		escribir(pixelArt(icono, paletaFarol(LLAMA_TENUE)), ASSETS + "textures/item/farol_vigilia_tenue.png");

		// Textura de bloque con el mapa UV de minecraft:block/template_lantern y template_hanging_lantern:
		// tapa (1,0)-(5,2), cuerpo (0,2)-(6,9), arriba/abajo (0,9)-(6,15), gancho (11,1)-(14,5) y (11,6)-(14,12).
		String[] bloque = {
				".hlmd......Kh...",
				".lAam......d.d..",
				"dhllmd.....dld..",
				"l5445d......m...",
				"l4224d..........",
				"h3113m.......h..",
				"h3113d......dld.",
				"l4224d......d.d.",
				"dmmmmK......dld.",
				"dmmmmd......d.d.",
				"mhllmd......dmd.",
				"mlAamd..........",
				"mlaamd..........",
				"mmmddd..........",
				"dddddK..........",
				"................"};
		escribir(pixelArt(bloque, paletaFarol(LLAMA)), ASSETS + "textures/block/farol_vigilia.png");
		escribir(pixelArt(bloque, paletaFarol(VIDRIO)), ASSETS + "textures/block/farol_vigilia_apagado.png");
		escribir(pixelArt(bloque, paletaFarol(LLAMA_TENUE)), ASSETS + "textures/block/farol_vigilia_tenue.png");
	}

	/** Pluma Onírica: pluma diagonal con vexilos en capas violetas que se aclaran hacia la punta. */
	static void pluma() throws Exception {
		int quill = 0xFF8C7AA8, raquis = 0xFFF3ECFF;
		int[] arriba = {0xFFD9C6FF, 0xFFB08AF0, 0xFF8C62D4, 0xFF5B3A99};
		int[] abajo = {0xFF9C78DE, 0xFF7A54BE, 0xFF5E3CA0, 0xFF3C2470};
		int[] punta = {0xFFFFFFFF, 0xFFCFF2FF, 0xFF9AD8FF, 0xFF6AA8E0};
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				int s = x + y, t = x - y;
				int c = 0;
				if (s == 15 && t >= -13 && t <= 11) {
					c = t <= -9 ? quill : raquis;
				} else if (s < 15) {
					int d = 15 - s;
					int ancho = t < -8 ? 0 : t <= -6 ? 1 : t <= -3 ? 2 : t <= 0 ? 3 : t <= 6 ? 4 : t <= 8 ? 3 : t <= 9 ? 2 : t <= 10 ? 1 : 0;
					boolean muesca = (t == -1 || t == 4) && d >= 3;
					if (d <= ancho && !muesca) {
						c = color(t, d == ancho ? 3 : d == 1 ? 0 : d == 2 ? 1 : 2, arriba, punta);
					}
				} else {
					int d = s - 15;
					int ancho = t < -8 ? 0 : t <= -6 ? 1 : t <= -2 ? 2 : t <= 6 ? 3 : t <= 8 ? 2 : t <= 9 ? 1 : 0;
					boolean muesca = (t == 2) && d >= 2;
					if (d <= ancho && !muesca) {
						c = color(t, d == ancho ? 3 : d == 1 ? 0 : d == 2 ? 1 : 2, abajo, punta);
					}
				}
				img.setRGB(x, y, c);
			}
		}
		// Destellos oníricos junto a la punta.
		img.setRGB(15, 0, 0xFFCFF2FF);
		img.setRGB(14, 4, 0xB0FFFFFF);
		escribir(img, ASSETS + "textures/item/pluma_onirica.png");
	}

	static int color(int t, int capa, int[] base, int[] punta) {
		capa = Math.min(3, capa);
		if (t >= 9) {
			return punta[capa];
		}
		if (t >= 7) {
			return mezcla(base[capa], punta[capa], 0.5);
		}
		return base[capa];
	}

	static void te() throws Exception {
		// b/g/G vidrio, k/c/C corcho, r cordel, t/T/u/y té, f/F flores de valeriana, e tallo, o pétalo flotando
		Map<Character, Integer> p = new java.util.HashMap<>();
		p.put('b', 0xFF4F78AC);
		p.put('g', 0xFF9FC3E0);
		p.put('G', 0xFFDDF0FF);
		p.put('k', 0xFF5C3A20);
		p.put('c', 0xFF8A5A33);
		p.put('C', 0xFFB57A45);
		p.put('r', 0xFFE8DCC0);
		p.put('t', 0xFFB8892E);
		p.put('T', 0xFFD9AE4A);
		p.put('u', 0xFF8C6420);
		p.put('y', 0xFFF6DD8A);
		p.put('f', 0xFFFBE2F0);
		p.put('F', 0xFFE58FBF);
		p.put('e', 0xFF5E9A3A);
		p.put('o', 0xFFF4B8D8);
		escribir(pixelArt(new String[]{
				"............FfF.",
				"......kCCk..fFf.",
				"......kcck...e..",
				".....rbGgbr.e...",
				"......bGgb.e....",
				".....bG..gb.....",
				"....bG....gb....",
				"...bGyTTTTtgb...",
				"..bGyTTTTTttub..",
				"..bgTToTTttuub..",
				"..bgTTTTttuuub..",
				"..bgtTTttuuuub..",
				"..bbttttuuuubb..",
				"...bbuuuuuubb...",
				"....bbbbbbbb....",
				"................"}, p), ASSETS + "textures/item/te_valeriana.png");
	}

	/** Atrapasueños: aro de madera con red tejida, cuentas y tres plumas oníricas colgando. */
	static void atrapasuenos() throws Exception {
		int[] madera = {0xFFC28A4E, 0xFF9A6534, 0xFF6B4423};
		int hilo = 0xFFE9E0CC, hiloSombra = 0xFFB0A488;
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		double cx = 7.5, cy = 5.5;
		for (int y = 0; y < 12; y++) {
			for (int x = 0; x < 16; x++) {
				double dx = x + 0.5 - cx, dy = y + 0.5 - cy;
				double r = Math.sqrt(dx * dx + dy * dy);
				if (r >= 4.4 && r < 5.5) {
					// Luz desde arriba a la izquierda.
					double luz = (-dx - dy) / r;
					img.setRGB(x, y, luz > 0.45 ? madera[0] : luz > -0.45 ? madera[1] : madera[2]);
				}
			}
		}
		// Red: anillo interior y radios hacia la cuenta central.
		int[][] red = {
				{7, 2}, {5, 3}, {9, 3}, {4, 5}, {10, 5}, {5, 7}, {9, 7}, {7, 8},
				{6, 2}, {8, 2}, {4, 4}, {10, 4}, {4, 6}, {10, 6}, {6, 8}, {8, 8},
				{7, 4}, {6, 5}, {8, 5}, {7, 6}, {6, 3}, {8, 7}};
		for (int[] c : red) {
			img.setRGB(c[0], c[1], c[1] >= 6 ? hiloSombra : hilo);
		}
		img.setRGB(7, 5, 0xFF5FC6E8);
		img.setRGB(7, 0, madera[1]);
		// Cordeles, cuentas y plumas.
		int cuenta = 0xFF5FC6E8, cuentaRoja = 0xFFC4324A;
		int[] plumas = {0xFFE6D8FF, 0xFFB28CF0, 0xFF8A62CF, 0xFF5B3A99};
		for (int col : new int[]{3, 7, 11}) {
			int inicio = col == 7 ? 11 : 9;
			for (int y = inicio; y <= 11; y++) {
				img.setRGB(col, y, hilo);
			}
			img.setRGB(col, 12, col == 7 ? cuentaRoja : cuenta);
			img.setRGB(col - 1, 13, plumas[0]);
			img.setRGB(col, 13, plumas[1]);
			img.setRGB(col + 1, 13, plumas[2]);
			img.setRGB(col - 1, 14, plumas[1]);
			img.setRGB(col, 14, plumas[2]);
			img.setRGB(col + 1, 14, plumas[3]);
			img.setRGB(col, 15, plumas[3]);
		}
		escribir(img, ASSETS + "textures/block/atrapasuenos.png");
	}

	static void hud() throws Exception {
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
