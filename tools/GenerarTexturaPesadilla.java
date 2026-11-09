import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Genera la textura espectral de la pesadilla (y su capa emisiva) sobre el mapa UV del modelo
 * ({@code PesadillaModelo}, 256x256). Es arte propio: cada píxel se pinta según el punto 3D de la caja y la cara
 * a la que corresponde (lomo oscuro, vientre más claro, membranas translúcidas con venas, cresta, ojos y dientes).
 * Uso: java tools/GenerarTexturaPesadilla.java   (desde la raíz del proyecto)
 */
public class GenerarTexturaPesadilla {
	static final String SALIDA = "src/main/resources/assets/insomnio/textures/entity/";
	static final int TAM = 256;

	/** Paleta: de negro violáceo a lavanda pálida. */
	static final int[] PALETA = {0xFF07040D, 0xFF150B26, 0xFF2A1748, 0xFF45286E, 0xFF6B4B9A, 0xFFA796D0};

	enum Tipo { CUERPO, MEMBRANA, PUNTA_ALA, CRESTA, COLA, COLA_PUNTA, ALETA, PATA, GARRA, CABEZA, PICO, MANDIBULA }

	/** Cajas sin espejo del modelo: tipo, u, v, origen (x, y, z) y tamaño (ancho, alto, fondo). */
	static final Object[][] CAJAS = {
			{Tipo.CUERPO, 0, 46, -5, -5, -7, 10, 10, 14},
			{Tipo.CUERPO, 74, 27, -2, -1, -8.5, 4, 5, 8},           // cuello
			{Tipo.CRESTA, 48, 46, 0, -15, -13, 0, 12, 19},
			{Tipo.CABEZA, 0, 79, -3, -6, -8, 6, 7, 9},
			{Tipo.PICO, 74, 10, -1, -3, -22, 2, 3, 14},
			{Tipo.PICO, 51, 78, -2, -7, -32, 4, 9, 10},
			{Tipo.MANDIBULA, 0, 0, -1.5, -3, -23.5, 3, 8, 9},
			{Tipo.MANDIBULA, 71, 62, -0.5, -1, -15, 1, 3, 15},
			{Tipo.MEMBRANA, 12, 36, 0.5, 0.5, 2, 26, 0, 10},
			{Tipo.CUERPO, 72, 42, 0.5, -1, -2, 26, 3, 4},           // brazo
			{Tipo.GARRA, 30, 87, -1.5, 0, -4, 3, 3, 4},             // mano
			{Tipo.PUNTA_ALA, 0, 0, 0, 0, 1, 26, 0, 24},
			{Tipo.CUERPO, 72, 49, 0, -1, -1, 26, 2, 2},             // dedo del ala
			{Tipo.PATA, 25, 70, -2, 0, -0.5, 5, 0, 13},
			{Tipo.GARRA, 98, 30, -2.5, 0, 0, 5, 4, 4},
			{Tipo.COLA, 41, 46, -3, 0, -0.5, 6, 0, 19},
			{Tipo.ALETA, 0, 51, 0, -5, 0, 0, 9, 19},
			{Tipo.COLA_PUNTA, 29, 46, -3, 0, 0, 6, 0, 19},
	};

	static final BufferedImage BASE = new BufferedImage(TAM, TAM, BufferedImage.TYPE_INT_ARGB);
	static final BufferedImage EMISIVA = new BufferedImage(TAM, TAM, BufferedImage.TYPE_INT_ARGB);
	static final boolean[][] PINTADO = new boolean[TAM][TAM];

	public static void main(String[] args) throws Exception {
		int indice = 0;
		for (Object[] c : CAJAS) {
			pintarCaja((Tipo) c[0], (int) c[1], (int) c[2], num(c[3]), num(c[4]), num(c[5]),
					(int) num(c[6]), (int) num(c[7]), (int) num(c[8]), indice++);
		}
		new File(SALIDA).mkdirs();
		ImageIO.write(BASE, "png", new File(SALIDA + "pesadilla.png"));
		ImageIO.write(EMISIVA, "png", new File(SALIDA + "pesadilla_emisiva.png"));
		System.out.println("  " + SALIDA + "pesadilla.png");
		System.out.println("  " + SALIDA + "pesadilla_emisiva.png");
	}

	static double num(Object o) {
		return ((Number) o).doubleValue();
	}

	/** Recorre las seis caras con el mismo mapa UV que ModelPart.Cuboid de vanilla. */
	static void pintarCaja(Tipo tipo, int u, int v, double x0, double y0, double z0, int w, int h, int d, int semilla) {
		int f4 = u, f5 = u + d, f6 = u + d + w, f7 = u + d + 2 * w, f8 = u + 2 * d + w, f9 = u + 2 * d + 2 * w;
		int f10 = v, f11 = v + d, f12 = v + d + h;
		// Arriba (y mínima: el lomo) y abajo (vientre): x de izquierda a derecha, z de atrás (v) hacia delante.
		for (int pu = f5; pu < f6; pu++) {
			for (int pv = f10; pv < f11; pv++) {
				double x = x0 + (pu - f5) + 0.5, z = z0 + d - (pv - f10) - 0.5;
				pintar(pu, pv, tipo, Cara.ARRIBA, x, y0, z, x0, y0, z0, w, h, d, borde(pu, pv, f5, f6, f10, f11), semilla);
			}
		}
		for (int pu = f6; pu < f7; pu++) {
			for (int pv = f10; pv < f11; pv++) {
				double x = x0 + (pu - f6) + 0.5, z = z0 + d - (pv - f10) - 0.5;
				pintar(pu, pv, tipo, Cara.ABAJO, x, y0 + h, z, x0, y0, z0, w, h, d, borde(pu, pv, f6, f7, f10, f11), semilla);
			}
		}
		for (int pv = f11; pv < f12; pv++) {
			double y = y0 + (pv - f11) + 0.5;
			for (int pu = f4; pu < f5; pu++) {
				pintar(pu, pv, tipo, Cara.LADO, x0, y, z0 + (pu - f4) + 0.5, x0, y0, z0, w, h, d, borde(pu, pv, f4, f5, f11, f12), semilla);
			}
			for (int pu = f5; pu < f6; pu++) {
				pintar(pu, pv, tipo, Cara.FRENTE, x0 + (pu - f5) + 0.5, y, z0, x0, y0, z0, w, h, d, borde(pu, pv, f5, f6, f11, f12), semilla);
			}
			for (int pu = f6; pu < f8; pu++) {
				pintar(pu, pv, tipo, Cara.LADO, x0 + w, y, z0 + d - (pu - f6) - 0.5, x0, y0, z0, w, h, d, borde(pu, pv, f6, f8, f11, f12), semilla);
			}
			for (int pu = f8; pu < f9; pu++) {
				pintar(pu, pv, tipo, Cara.ATRAS, x0 + w - (pu - f8) - 0.5, y, z0 + d, x0, y0, z0, w, h, d, borde(pu, pv, f8, f9, f11, f12), semilla);
			}
		}
	}

	enum Cara { ARRIBA, ABAJO, LADO, FRENTE, ATRAS }

	static boolean borde(int pu, int pv, int u1, int u2, int v1, int v2) {
		return pu == u1 || pu == u2 - 1 || pv == v1 || pv == v2 - 1;
	}

	static void pintar(int pu, int pv, Tipo tipo, Cara cara, double x, double y, double z,
			double x0, double y0, double z0, int w, int h, int d, boolean borde, int semilla) {
		if (pu < 0 || pv < 0 || pu >= TAM || pv >= TAM || PINTADO[pv][pu]) {
			return;
		}
		PINTADO[pv][pu] = true;
		double n = ruido(x * 0.45 + semilla * 17.3, y * 0.45, z * 0.45);
		double grano = hash(pu, pv);
		int alfa = 255;
		double t;
		int emisivo = 0;

		switch (tipo) {
			case MEMBRANA, PUNTA_ALA -> {
				double ancho = w;
				double fx = (x - x0) / ancho;
				double fondo = z - z0;
				double limite = tipo == Tipo.MEMBRANA ? d - 0.6 - 1.4 * fx : 0.8 + (d - 1.5) * Math.pow(Math.max(0, 1 - fx), 0.85);
				limite -= 1.6 * ruido(x * 0.9, 3.1, semilla);
				if (fondo > limite) {
					alfa = 0;
					t = 0;
					break;
				}
				double vena = Math.sin(x * 0.55 + fondo * 0.22 + 0.7 * Math.sin(fondo * 0.35));
				boolean esVena = vena > 0.92;
				t = 0.3 + 0.25 * n - 0.1 * (fondo / d) + (esVena ? 0.28 : 0);
				alfa = (int) (235 - 90 * (fondo / Math.max(1, limite)));
				if (fondo > limite - 1.2) {
					t -= 0.12;
					alfa = Math.min(255, alfa + 40);
				}
				if (esVena && grano > 0.35) {
					emisivo = color(150, 0xFF9A6BFF);
				}
			}
			case CRESTA, ALETA -> {
				double tz = (z - z0) / d;
				double fy = y;
				boolean dentro;
				double distBorde;
				if (tipo == Tipo.CRESTA) {
					double arriba = -3 - 12 * Math.pow(tz, 0.45);
					double abajo = -3 - 12 * Math.pow(tz, 1.6) + 1.0;
					dentro = fy > arriba && fy < Math.min(abajo + 2.5, -3);
					distBorde = Math.min(fy - arriba, Math.abs(Math.min(abajo + 2.5, -3) - fy));
				} else {
					double centro = y0 + h / 2.0;
					double medio = (h / 2.0) * Math.pow(Math.sin(Math.PI * Math.min(1, tz * 1.05)), 0.7);
					dentro = Math.abs(fy - centro) < medio;
					distBorde = medio - Math.abs(fy - centro);
				}
				if (!dentro) {
					alfa = 0;
					t = 0;
					break;
				}
				t = 0.42 + 0.2 * n + 0.15 * tz;
				if (distBorde < 1.0) {
					t += 0.25;
					if (grano > 0.4) {
						emisivo = color(170, 0xFF9A6BFF);
					}
				}
				double vena = Math.sin(tz * 22 + fy * 0.4);
				if (vena > 0.9) {
					t += 0.15;
				}
				alfa = 245;
			}
			case COLA, COLA_PUNTA, PATA -> {
				double tz = (z - z0) / d;
				double centro = x0 + w / 2.0 + (tipo == Tipo.PATA ? 0.5 : 0);
				double medio = switch (tipo) {
					case COLA -> 3 - 1.4 * tz;
					case COLA_PUNTA -> 1.6 * (1 - tz) + 0.2;
					default -> 2.5 - 1.2 * tz;
				};
				if (Math.abs(x - centro) > medio) {
					alfa = 0;
					t = 0;
					break;
				}
				t = 0.4 + 0.2 * n - (cara == Cara.ARRIBA ? 0.1 : -0.05);
				if (medio - Math.abs(x - centro) < 0.8) {
					t -= 0.12;
				}
			}
			default -> {
				// Sólidos: lomo oscuro, vientre más claro y degradado en los lados.
				t = 0.5 + 0.24 * (n - 0.5);
				switch (cara) {
					case ARRIBA -> t -= 0.12;
					case ABAJO -> t += 0.16;
					case LADO, FRENTE, ATRAS -> t += 0.22 * ((y - y0) / Math.max(1, h)) - 0.08;
				}
				if (tipo == Tipo.GARRA) {
					t -= 0.1;
					if ((cara == Cara.FRENTE || cara == Cara.ABAJO) && (Math.floor(x - x0) % 2 == 0)) {
						t = 0.95;
					}
				}
				if (tipo == Tipo.CABEZA && cara == Cara.LADO) {
					// Ojos: 2x2 cerca del frente y arriba, a cada lado.
					if (z >= z0 + 1 && z < z0 + 3 && y >= y0 + 1.5 && y < y0 + 3.5) {
						t = 1.0;
						emisivo = color(255, 0xFFFF2840);
					} else if (z >= z0 + 0.5 && z < z0 + 3.5 && y >= y0 + 1 && y < y0 + 4) {
						t = 0.05;
					}
				}
				if ((tipo == Tipo.PICO || tipo == Tipo.MANDIBULA) && cara == Cara.LADO) {
					// Dientes finos a lo largo del borde del pico.
					boolean filo = tipo == Tipo.PICO ? y > y0 + h - 1 : y < y0 + 1;
					if (filo && ((int) Math.floor(z)) % 2 == 0) {
						t = 0.92;
						if (grano > 0.5) {
							emisivo = color(120, 0xFFFF2840);
						}
					}
				}
				if (borde) {
					t -= 0.1;
				}
				if (emisivo == 0 && grano > 0.992) {
					emisivo = color(200, 0xFF9A6BFF);
				}
			}
		}
		if (alfa > 0) {
			t += (grano - 0.5) * 0.08;
			BASE.setRGB(pu, pv, (alfa << 24) | (paleta(t) & 0xFFFFFF));
		}
		EMISIVA.setRGB(pu, pv, alfa > 0 ? emisivo : 0);
	}

	static int color(int alfa, int argb) {
		return (alfa << 24) | (argb & 0xFFFFFF);
	}

	static int paleta(double t) {
		t = Math.max(0, Math.min(1, t));
		double pos = t * (PALETA.length - 1);
		int i = Math.min((int) pos, PALETA.length - 2);
		double f = pos - i;
		int a = PALETA[i], b = PALETA[i + 1];
		int r = (int) Math.round(((a >> 16) & 0xFF) * (1 - f) + ((b >> 16) & 0xFF) * f);
		int g = (int) Math.round(((a >> 8) & 0xFF) * (1 - f) + ((b >> 8) & 0xFF) * f);
		int bl = (int) Math.round((a & 0xFF) * (1 - f) + (b & 0xFF) * f);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	static double hash(int x, int y) {
		int h = x * 374761393 + y * 668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		h ^= h >>> 16;
		return (h & 0xFFFF) / 65535.0;
	}

	static double hash3(int x, int y, int z) {
		int h = x * 374761393 + y * 668265263 + z * 1442695041;
		h = (h ^ (h >>> 13)) * 1274126177;
		h ^= h >>> 16;
		return (h & 0xFFFF) / 65535.0;
	}

	/** Ruido de valor 3D suavizado (0-1). */
	static double ruido(double x, double y, double z) {
		int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
		double fx = suave(x - xi), fy = suave(y - yi), fz = suave(z - zi);
		double r = 0;
		for (int dx = 0; dx <= 1; dx++) {
			for (int dy = 0; dy <= 1; dy++) {
				for (int dz = 0; dz <= 1; dz++) {
					double peso = (dx == 1 ? fx : 1 - fx) * (dy == 1 ? fy : 1 - fy) * (dz == 1 ? fz : 1 - fz);
					r += peso * hash3(xi + dx, yi + dy, zi + dz);
				}
			}
		}
		return r;
	}

	static double suave(double t) {
		return t * t * (3 - 2 * t);
	}
}
