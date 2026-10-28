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
