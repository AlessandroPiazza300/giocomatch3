package it.universita.giocomatch3.vista;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class AvvioDesktop {

    public static void main(String[] args) {

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Gioco Match-3");
        config.setWindowedMode(700, 512);

        new Lwjgl3Application(new GiocoPrincipale(), config);
    }
}
