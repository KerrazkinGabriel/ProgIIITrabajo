package domain;

import java.util.ArrayList;

public class GestorCines {

	private ArrayList<Cine> cines = new ArrayList<Cine>();

	public GestorCines() {

		cines.add(new Cine("Cines Max Center", "Bilbao", "Centro Comercial Max Center", "Miercoles 2x1"));
		cines.add(new Cine("C.C Zubiarte", "Bilbao", "Centro Comercial Zubiarte", "Estudiantes -20%"));
		cines.add(new Cine("C.C. Artea", "Bilbao", "Centro Comercial Artea",
				"Si vienes acompañado de 5 personas te llevas unas palomitas gratis"));
		cines.add(new Cine("Cines Nervión", "Bilbao", "Calle Nervión 10", "Socios -10%"));

		cines.add(new Cine("Cines Antiguo Berri", "Donosti", "Calle Matía 8", "Jueves entrada a 5€"));
		cines.add(new Cine("C.C. Garbera", "Donosti", "Centro Comercial Garbera", "Premium -20%"));
		cines.add(new Cine("C.C. Urbil", "Donosti", "Centro comercial Urbil", "Socios -10%"));
		cines.add(new Cine("Cines Txingudi", "Donosti", "Avenida Txingudi 3", "Domingos, palomitas pequeñas gratis"));

		cines.add(new Cine("C.C. Boulevard", "Vitoria", "Centro comercial Boulevard", "Socios -10%"));
		cines.add(new Cine("C.C. Lakua", "Vitoria", "Centro comercial Lakua", "Estudiantes -20%"));
		cines.add(new Cine("Cines Gorbeia", "Vitoria", "Calle Gorbeia 12", "Premium -20%"));

	}

	public ArrayList<Cine> getCines() {
		return cines;
	}

	// Devolvemos la lista de zonas sin repetirlas
	public ArrayList<String> getZonas() {
		ArrayList<String> zonas = new ArrayList<String>();
		for (Cine c : cines) {
			if (!zonas.contains(c.getZona())) {
				zonas.add(c.getZona());
			}
		}
		return zonas;
	}

	// Devolvemos solo los cines de una zona:

	public ArrayList<Cine> cinePorZona(String zona) {
		ArrayList<Cine> resultado = new ArrayList<Cine>();
		for (Cine c : cines) {
			if (c.getZona().equals(zona)) {
				resultado.add(c);
			}
		}
		return resultado;
	}

}
