package it.universita.giocomatch3.controllo;

import it.universita.giocomatch3.modello.Cella;
import it.universita.giocomatch3.modello.Griglia;

public class GestoreGioco {

    private Griglia griglia;
    private int punteggio;

    private boolean inAnimazione = false;
    private boolean[] colonneCaduta = new boolean[8];
    private int[] rigaPartenzaCaduta = new int[8];
    private float timerAnimazione = 0;
    private boolean gravitaAppenaApplicata = false;
    private boolean attesaFineCaduta = false;

    private int combo = 1;

    public GestoreGioco() {
        griglia = new Griglia(8, 8);
        punteggio = 0;
        for (int i=0;i<8;i++) {
        	rigaPartenzaCaduta[i]=-1;
        }
    }
    public void provaScambio(int r1, int c1, int r2, int c2) {
        if (inAnimazione) return;
        attesaFineCaduta = false;
        gravitaAppenaApplicata=false;
        Cella[][] g = griglia.getGriglia();
        // CASO SPECIALE
        if (g[r1][c1].isSpeciale() || g[r2][c2].isSpeciale()) {

            griglia.scambia(r1, c1, r2, c2);

            int rFinale;
            int cFinale;

            if (g[r2][c2].isSpeciale()) {
                rFinale = r2;
                cFinale = c2;
            } else {
                rFinale = r1;
                cFinale = c1;
            }
            esplodiArea(rFinale, cFinale);
            inAnimazione = true;
            timerAnimazione = 0;
            combo = 1;
            return;
        }
        // SCAMBIO NORMALE
        griglia.scambia(r1, c1, r2, c2);
        if (griglia.esisteMatch()) {
            inAnimazione = true;
            timerAnimazione = 0;
            combo = 1;
        } else {
            // annulla se non valido
            griglia.scambia(r1, c1, r2, c2);
        }
    }
    public void aggiorna(float delta) {
        if (!inAnimazione) return;
        timerAnimazione += delta;
        
        // ASPETTO CHE LA CADUTA FINISCA
        if(attesaFineCaduta){
            if(timerAnimazione > 0.8f){
                attesaFineCaduta = false;
                timerAnimazione = 0;
            }else{
                return;
            }
        }
        if (timerAnimazione > 0.25f) {
            boolean[][] match = griglia.trovaMatch();
            int celle = contaMatch(match);
            if (griglia.isBonusCinque()) {
                punteggio += 1000;
                griglia.resetBonusCinque();
            }
            if (celle > 0) {
                punteggio += celle * 10 * combo;
                salvaCaduta(match);
                griglia.rimuoviMatch(match);
                colonneCaduta = griglia.applicaGravita();
                gravitaAppenaApplicata = true;
                attesaFineCaduta = true;
                combo++;
                timerAnimazione = 0;
            } 
            else {
                // FINE DEFINITIVA DEL TURNO
                inAnimazione = false;
                combo = 1;
            }
        }
    }
    private void esplodiArea(int r, int c) {
        Cella[][] g = griglia.getGriglia();
        for (int i = r - 1; i <= r + 1; i++) {
            for (int j = c - 1; j <= c + 1; j++) {
                if (i >= 0 && i < 8 && j >= 0 && j < 8) {
                    if (g[i][j] != null) {
                        g[i][j] = null;
                        punteggio += 20;
                    }
                }
            }
        }
        griglia.applicaGravita();
    }
    private void salvaCaduta(boolean[][] match){
        for(int c = 0; c < 8; c++){
            int rigaMinima = 8;
            for(int r = 0; r < 8; r++){
                if(match[r][c]){
                    if(r < rigaMinima){
                        rigaMinima = r;
                    }
                }
            }
            if(rigaMinima != 8){
                rigaPartenzaCaduta[c] = rigaMinima;
            }
        }
    } 

    private int contaMatch(boolean[][] match) {

        int count = 0;
        for (int i = 0; i < match.length; i++) {
            for (int j = 0; j < match[0].length; j++) {
                if (match[i][j]) count++;
            }
        }
        return count;
    }
    public boolean[][][] trovaMosseValide() {
        return griglia.trovaMosseValide();
    }

    public boolean haMosseDisponibili() {

        boolean[][][] mosse = griglia.trovaMosseValide();

        for (int i = 0; i < mosse.length; i++) {
            for (int j = 0; j < mosse[0].length; j++) {

                for (int k = 0; k < 4; k++) {
                    if (mosse[i][j][k]) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public Griglia getGriglia() {
        return griglia;
    }

    public boolean isInAnimazione() {
        return inAnimazione;
    }
    
    public boolean isGravitaAppenaApplicata() {
    	return gravitaAppenaApplicata;
    }
    public void resetGravitaAppenaApplicata() {
    	gravitaAppenaApplicata = false;
    }
    public boolean [] getColonneCaduta() {
    	return colonneCaduta;
    }
    public int[] getRigaPartenzaCaduta() {
    	return rigaPartenzaCaduta;
    }
    
}