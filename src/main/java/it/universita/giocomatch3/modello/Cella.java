package it.universita.giocomatch3.modello;

public class Cella {
	
	private int tipo;
	private boolean speciale;
	
	public Cella (int tipo) {
		this.tipo = tipo;
		this.speciale = false;
	}
	
	public int getTipo() {
		return tipo;
	}
	
	public boolean isSpeciale() {
		return speciale;
	}
	
	public void setSpeciale(boolean speciale) {
		this.speciale = speciale;
	}

}
