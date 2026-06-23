package it.universita.giocomatch3.vista;

public class CellaAnimata {
	
	public float x;
	public float y;
	public float yTarget;
	
	public int tipo;
	
	public CellaAnimata(int tipo, float x, float y){
		this.tipo = tipo;
		this.x = x;
		this.y = y;
		this.yTarget = y;
	}
	
	public void aggiorna(float delta) {
		
		float velocita = 300f;
		
		if(y> yTarget) {
			y -= velocita * delta;
			
			if (y< yTarget) {
				y = yTarget;
			}
		}
	}

}
