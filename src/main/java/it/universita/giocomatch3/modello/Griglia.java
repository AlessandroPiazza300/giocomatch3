package it.universita.giocomatch3.modello;

import java.util.Random;

public class Griglia {

    private Cella[][] griglia;
    private int righe;
    private int colonne;
    private Random random;

    private boolean bonusCinque = false;

    public Griglia(int righe, int colonne) {
        this.righe = righe;
        this.colonne = colonne;
        this.random = new Random();

        griglia = new Cella[righe][colonne];
        inizializzaGriglia();
    }

    private void inizializzaGriglia() {

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {

                int tipo;

                do {
                    tipo = random.nextInt(5);
                } while (creaMatch(i, j, tipo));

                griglia[i][j] = new Cella(tipo);
            }
        }
    }

    private boolean creaMatch(int r, int c, int tipo) {

        if (c >= 2) {
            if (griglia[r][c - 1] != null && griglia[r][c - 2] != null && griglia[r][c - 1].getTipo() == tipo&& griglia[r][c - 2].getTipo() == tipo) {
                return true;
            }
        }

        if (r >= 2) {
            if (griglia[r - 1][c] != null && griglia[r - 2][c] != null && griglia[r - 1][c].getTipo() == tipo && griglia[r - 2][c].getTipo() == tipo) {
                return true;
            }
        }

        return false;
    }

    public void scambia(int r1, int c1, int r2, int c2) {
        Cella tmp = griglia[r1][c1];
        griglia[r1][c1] = griglia[r2][c2];
        griglia[r2][c2] = tmp;
    }

    // =========================
    // 🔥 MATCH "REALE" (MODIFICA STATO)
    // =========================

    public boolean[][] trovaMatch() {

        boolean[][] match = new boolean[righe][colonne];
        bonusCinque = false;

        // ORIZZONTALE
        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne - 2; j++) {

                if (griglia[i][j] == null) continue;

                int tipo = griglia[i][j].getTipo();
                int count = 1;

                for (int k = j + 1; k < colonne; k++) {
                    if (griglia[i][k] != null && griglia[i][k].getTipo() == tipo) {
                        count++;
                    } else break;
                }

                if (count >= 3) {

                    for (int k = 0; k < count; k++) {
                        match[i][j + k] = true;
                    }

                    if (count == 4 && griglia[i][j] != null) {
                        griglia[i][j].setSpeciale(true);
                    }

                    if (count >= 5) bonusCinque = true;
                }
            }
        }

        // VERTICALE
        for (int j = 0; j < colonne; j++) {
            for (int i = 0; i < righe - 2; i++) {

                if (griglia[i][j] == null) continue;

                int tipo = griglia[i][j].getTipo();
                int count = 1;

                for (int k = i + 1; k < righe; k++) {
                    if (griglia[k][j] != null && griglia[k][j].getTipo() == tipo) {
                        count++;
                    } else break;
                }

                if (count >= 3) {

                    for (int k = 0; k < count; k++) {
                        match[i + k][j] = true;
                    }

                    if (count == 4 && griglia[i][j] != null) {
                        griglia[i][j].setSpeciale(true);
                    }

                    if (count >= 5) bonusCinque = true;
                }
            }
        }

        return match;
    }

    public boolean[][] trovaMatchSicuro() {

        boolean[][] match = new boolean[righe][colonne];

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne - 2; j++) {

                if (griglia[i][j] == null) continue;

                int tipo = griglia[i][j].getTipo();
                int count = 1;

                for (int k = j + 1; k < colonne; k++) {
                    if (griglia[i][k] != null && griglia[i][k].getTipo() == tipo) {
                        count++;
                    } else break;
                }

                if (count >= 3) {
                    for (int k = 0; k < count; k++) {
                        match[i][j + k] = true;
                    }
                }
            }
        }

        for (int j = 0; j < colonne; j++) {
            for (int i = 0; i < righe - 2; i++) {

                if (griglia[i][j] == null) continue;

                int tipo = griglia[i][j].getTipo();
                int count = 1;

                for (int k = i + 1; k < righe; k++) {
                    if (griglia[k][j] != null && griglia[k][j].getTipo() == tipo) {
                        count++;
                    } else break;
                }

                if (count >= 3) {
                    for (int k = 0; k < count; k++) {
                        match[i + k][j] = true;
                    }
                }
            }
        }

        return match;
    }

    public boolean[][][] trovaMosseValide() {

        boolean[][][] mosse = new boolean[righe][colonne][4];

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {

                // destra
                if (j < colonne - 1) {
                    scambia(i, j, i, j + 1);

                    if (esisteMatchSicuro()) {
                        mosse[i][j][0] = true;
                        mosse[i][j + 1][1] = true;
                    }

                    scambia(i, j, i, j + 1);
                }

                // giù
                if (i < righe - 1) {
                    scambia(i, j, i + 1, j);

                    if (esisteMatchSicuro()) {
                        mosse[i][j][3] = true;
                        mosse[i + 1][j][2] = true;
                    }

                    scambia(i, j, i + 1, j);
                }
            }
        }

        return mosse;
    }

    public boolean esisteMatch() {

        boolean[][] match = trovaMatchSicuro();

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {
                if (match[i][j]) return true;
            }
        }

        return false;
    }

    public boolean esisteMatchSicuro() {

        boolean[][] match = trovaMatchSicuro();

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {
                if (match[i][j]) return true;
            }
        }

        return false;
    }

    public void rimuoviMatch(boolean[][] match) {

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {

                if (match[i][j]) {
                    if (griglia[i][j] != null && griglia[i][j].isSpeciale()) continue;
                    griglia[i][j] = null;
                }
            }
        }
    }

    public boolean[] applicaGravita() {
    	boolean[] colonneCambiate = new boolean[colonne];

        for (int col = 0; col < colonne; col++) {

            int spazioVuoto = 0;

            for (int row = 0; row < righe; row++) {

                if (griglia[row][col] == null) {
                    spazioVuoto++;
                } else if (spazioVuoto > 0) {
                    griglia[row - spazioVuoto][col] = griglia[row][col];
                    griglia[row][col] = null;
                    colonneCambiate[col]=true;
                }
            }

            for (int i = 0; i < spazioVuoto; i++) {
                griglia[righe - 1 - i][col] = new Cella(random.nextInt(5));
            }
            if(spazioVuoto>0) {
            	colonneCambiate[col]=true;
            }
        }
        return colonneCambiate;
    }

    public Cella[][] getGriglia() {
        return griglia;
    }
    
    public boolean isBonusCinque() {
    	return bonusCinque;
    }
    
    public void resetBonusCinque() {
    	bonusCinque = false;
    }
}