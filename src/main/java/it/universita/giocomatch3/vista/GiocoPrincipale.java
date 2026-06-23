package it.universita.giocomatch3.vista;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;

import it.universita.giocomatch3.controllo.GestoreGioco;
import it.universita.giocomatch3.modello.Cella;

public class GiocoPrincipale extends ApplicationAdapter {
    private GestoreGioco gestore;
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shape;
    private Texture[] gemme;
    private Texture gemmaSpeciale;
    private Texture ostacoloTexture;
    private int dimensioneCella = 64;
    private int grigliaSize = 8 * dimensioneCella;
    // SIDEBAR
    private int sidebarX;
    private int sidebarWidth;
    // STATO GIOCO
    private String statoGioco = "SPLASH";
    // USERNAME
    private String username = "";
    // BOTTONI
    private int btnX;
    private int btnY;
    private int btnW = 200;
    private int btnH = 80;
    private int btnMenuX;
    private int btnMenuY;
    private int btnMenuW = 220;
    private int btnMenuH = 70;
    private int btnSplashX;
    private int btnSplashY;
    private int btnSplashW = 220;
    private int btnSplashH = 70;
    // SELEZIONE GEMME
    private int selR = -1;
    private int selC = -1;
    // ANIMAZIONE CADUTA
    private float[][] posY;
    private float[][] targetY;
    private float[][]oldPosY;
    private boolean animazioneCadutaAttiva = false;
    // LIVELLI
    private int livello = 1;
    private boolean haVinto = false;
    private boolean[][] ostacoli;
    // ANIMAZIONE SPLASH
    private float animTimer = 0;
    private float pulseTimer = 0;
    @Override
    public void create() {
        gestore = new GestoreGioco();
        batch = new SpriteBatch();
        font = new BitmapFont();
        shape = new ShapeRenderer();
        sidebarX = grigliaSize;
        sidebarWidth = Gdx.graphics.getWidth() - sidebarX;
        btnSplashX = Gdx.graphics.getWidth() - btnSplashW - 20;
        btnSplashY = 20;
        btnMenuX = sidebarX + (sidebarWidth - btnMenuW) / 2;
        btnMenuY = 120;
        btnX = sidebarX + (sidebarWidth - btnW) / 2;
        btnY = Gdx.graphics.getHeight() / 2 - 100;
        ostacoli = new boolean[8][8];
        gemme = new Texture[5];
        gemme[0] = new Texture("immagini/gemma0-removebg-preview.png");
        gemme[1] = new Texture("immagini/gemma1-removebg-preview.png");
        gemme[2] = new Texture("immagini/gemma2-removebg-preview.png");
        gemme[3] = new Texture("immagini/gemma3-removebg-preview.png");
        gemme[4] = new Texture("immagini/gemma4-removebg-preview.png");
        gemmaSpeciale = new Texture("immagini/gemma_speciale-removebg-preview.png");
        ostacoloTexture = new Texture("immagini/blocco-removebg-preview.png");
        initPosizioni();
        Gdx.input.setInputProcessor(new InputAdapter(){
            @Override
            public boolean keyTyped(char character){
                if(statoGioco.equals("MENU")){
                    if(character == '\b' && username.length()>0){
                        username = username.substring(0, username.length()-1);
                    }else if(character!='\n' && character!='\r'){
                        username += character;
                    }
                }
                return true;
            }
            @Override
            public boolean touchDown(int x,int y,int pointer,int button){
                int my = Gdx.graphics.getHeight()-y;
                if(statoGioco.equals("SPLASH")){
                    if(clickSplash(x,my)){
                        statoGioco="MENU";
                    }
                    return true;
                }
                if(statoGioco.equals("MENU")){
                    if(clickMenu(x,my)){
                        statoGioco="PLAY";
                    }
                    return true;
                }
                if(statoGioco.equals("GAME_OVER")){
                    if(clickMenuFinale(x,my)){
                        tornaMenu();
                    }

                    return true;
                }
                if(haVinto){
                    if(clickNextLevel(x,my)){
                        avviaLivello2();
                    }
                    return true;
                }
                if(x < grigliaSize){
                    int c = x / dimensioneCella;
                    int r = my / dimensioneCella;
                    click(r,c);
                }
                return true;
            }
        });
    }
    private boolean clickMenuFinale(int x,int y){
        return x>=btnMenuX &&x<=btnMenuX+btnMenuW &&y>=btnMenuY &&y<=btnMenuY+btnMenuH;
    }
    private boolean clickSplash(int x,int y){
        return x>=btnSplashX &&x<=btnSplashX+btnSplashW &&y>=btnSplashY && y<=btnSplashY+btnSplashH;
    }
    private boolean clickMenu(int x,int y){
        return x>=btnX &&x<=btnX+btnW &&y>=btnY && y<=btnY+btnH;
    }
    private boolean clickNextLevel(int x,int y){
        int w=220;
        int h=70;
        int xB=sidebarX+(sidebarWidth-w)/2;
        int yB=120;
        return x>=xB && x<=xB+w && y>=yB && y<=yB+h;
    }
    private void tornaMenu() {
        statoGioco="MENU";
        username="";
        livello=1;
        haVinto=false;
        gestore=new GestoreGioco();
        initPosizioni();
    }
    // CLICK GEMME
    private void click(int r,int c){
        if(gestore.isInAnimazione())
            return;
        if(r<0 || r>=8 || c<0 || c>=8)
            return;
        if(livello==2 && ostacoli[r][c])
            return;
        if(selR==-1){
            selR=r;
            selC=c;
            return;
        }
        if(adiacenti(selR,selC,r,c)){
            gestore.provaScambio(selR,selC,r,c);
        }
        selR=-1;
        selC=-1;
    }
    private boolean adiacenti(int r1,int c1,int r2,int c2){
        return (Math.abs(r1-r2)==1 && c1==c2)
                ||
               (Math.abs(c1-c2)==1 && r1==r2);
    }
    // RENDER PRINCIPALE
    @Override
    public void render(){
        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if(statoGioco.equals("SPLASH")){
            drawSplash();
            return;
        }
        if(statoGioco.equals("MENU")){
            drawMenu();
            return;
        }
        float delta=Gdx.graphics.getDeltaTime();
        pulseTimer += delta;
        gestore.aggiorna(delta);
        if (gestore.isGravitaAppenaApplicata()) {
        	aggiornaAnimazioniCaduta();
        	gestore.resetGravitaAppenaApplicata();
        }
        updatePos(delta);
        if(livello==2 &&!gestore.haMosseDisponibili() &&!haVinto){
            statoGioco="GAME_OVER";
        }
        if(!haVinto && livello==1 &&gestore.getPunteggio()>=9000){
            haVinto=true;
        }
        if(livello==2 &&gestore.getPunteggio()>=4500 &&!haVinto){
            haVinto=true;
            statoGioco="GAME_OVER";
        }
        drawGrid();
        drawSidebar();
    }
    private void drawSplash(){
        animTimer += Gdx.graphics.getDeltaTime();
        float cx=Gdx.graphics.getWidth()/2f;
        float cy=Gdx.graphics.getHeight()/2f;
        float scale=2.5f+
                (float)Math.sin(animTimer*2)*0.3f;
        batch.begin();
        font.setColor(Color.GREEN);
        font.getData().setScale(scale);
        String testo="PROGETTO ESAME";
        GlyphLayout layout=new GlyphLayout(font,testo);
        font.draw(batch, testo,cx-layout.width/2,cy+layout.height/2);
        font.getData().setScale(1);
        batch.end();
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.2f,0.6f,1,1);
        shape.rect(btnSplashX, btnSplashY,btnSplashW,btnSplashH);
        shape.end();
        batch.begin();
        font.setColor(Color.WHITE);
        GlyphLayout b=new GlyphLayout(font,"VAI AL MENU");
        font.draw(batch, "VAI AL MENU",btnSplashX+(btnSplashW-b.width)/2,btnSplashY+45);
        batch.end();
    }
    // MENU
    private void drawMenu(){

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(0,0.6f,1,1);

        shape.rect(btnX,btnY,btnW,btnH);

        shape.end();


        // Campo username

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(Color.WHITE);

        shape.rect(120,340,250,40);

        shape.end();


        batch.begin();

        font.setColor(Color.GREEN);

        font.getData().setScale(2f);

        font.draw(batch,"MENU PRINCIPALE",120,460);

        font.getData().setScale(1f);

        font.draw(batch,"USERNAME:",120,420);


        font.setColor(Color.BLACK);

        font.draw(batch,username,130,368);


        font.setColor(Color.WHITE);

        font.draw(batch,"INIZIA",btnX+60,btnY+45);

        batch.end();
    }
    // SIDEBAR
    private void drawSidebar(){
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0,0,0,1);
        shape.rect(sidebarX,0,sidebarWidth,Gdx.graphics.getHeight());
        shape.end();
        batch.begin();
        float centerX=sidebarX+sidebarWidth/2;
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);
        font.draw(batch,"PLAYER",centerX-60, 460);
        font.draw(batch,username,centerX-40,420);
        font.draw(batch,"PUNTEGGIO",centerX-80,360);
        font.draw(batch,""+gestore.getPunteggio(),centerX-40,330);
        font.getData().setScale(1);
        if(statoGioco.equals("GAME_OVER")){
            font.getData().setScale(2);
            String msg=haVinto?
                    "HAI VINTO":
                    "HAI PERSO";
            GlyphLayout l=new GlyphLayout(font,msg);
            font.setColor(haVinto?Color.GREEN: Color.RED
            );
            font.draw(batch,msg,centerX-l.width/2,280);
            font.getData().setScale(1);
            batch.end();
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0.2f,0.6f,1,1);
            shape.rect(btnMenuX, 150,btnMenuW,btnMenuH);
            shape.end();
            batch.begin();
            font.setColor(Color.WHITE);
            font.draw(batch,"TORNA AL MENU",btnMenuX+30,195);
            batch.end();
            return;
        }
        if(haVinto && livello==1){
            font.setColor(Color.GREEN);
            font.draw(batch,"HAI VINTO",centerX-90,260);
            batch.end();
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0.2f,0.6f,1,1);
            shape.rect(sidebarX+(sidebarWidth-220)/2,120,220,70);
            shape.end();
            batch.begin();
            font.setColor(Color.WHITE);
            font.draw(batch,"PROSSIMO LIVELLO",sidebarX+40,165);
            batch.end();
            return;
        }
        batch.end();
    }
    // LIVELLO 2
    private void avviaLivello2(){
        livello=2;
        haVinto=false;
        gestore=new GestoreGioco();
        ostacoli=new boolean[8][8];
        for(int i=0;i<10;i++){
            int r;
            int c;
            do{
                r=(int)(Math.random()*8);
                c=(int)(Math.random()*8);
            }while(ostacoli[r][c]);
            ostacoli[r][c]=true;
        }
        initPosizioni();
    }
    // RESTART
    private void restart(){
        gestore=new GestoreGioco();
        statoGioco="PLAY";
        livello=1;
        haVinto=false;
        selR=-1;
        selC=-1;
        initPosizioni();
    }
    // DISEGNO GRIGLIA
    private void drawGrid(){
        batch.begin();
        Cella[][] g=gestore.getGriglia().getGriglia();
        for(int i=0;i<g.length;i++){
            for(int j=0;j<g[0].length;j++){
                float x=j*dimensioneCella;
                float y=posY[i][j];
                // OSTACOLI LIVELLO 2
                if(livello==2 && ostacoli[i][j]){
                    batch.draw(ostacoloTexture,x,y,dimensioneCella,dimensioneCella);
                    continue;
                }
                if(g[i][j]==null)
                    continue;
                Texture tex = g[i][j].isSpeciale()
                        ? gemmaSpeciale
                        : gemme[g[i][j].getTipo()];

                float size = dimensioneCella;

                float drawX = x;
                float drawY = y;
                
                if(i == selR && j == selC){

                    float scale = 1f + 0.10f * (float)Math.sin(pulseTimer * 8f);

                    size = dimensioneCella * scale;

                    drawX = x - (size - dimensioneCella) / 2f;

                    drawY = y - (size - dimensioneCella) / 2f;
        
                }
                
                batch.draw(tex, drawX,drawY,size,size);
            }
        }
        batch.end();
    }
    // INIZIALIZZAZIONE POSIZIONI
    private void initPosizioni(){
        Cella[][] g=gestore.getGriglia().getGriglia();
        posY=new float[g.length][g[0].length];
        targetY=new float[g.length][g[0].length];
        oldPosY = new float[g.length][g[0].length];
        for(int i=0;i<g.length;i++){
            for(int j=0;j<g[0].length;j++){
            	oldPosY[i][j]= i*dimensioneCella;
                float posizione=i*dimensioneCella;
                posY[i][j]=posizione;
                targetY[i][j]=posizione;
            }
        }
    }
    // GESTIONE CADUTA GEMME
    private void aggiornaAnimazioniCaduta(){

        Cella[][] g = gestore.getGriglia().getGriglia();

        boolean[] colonne = gestore.getColonneCaduta();

        int[] righePartenza = gestore.getRigaPartenzaCaduta();
        
        animazioneCadutaAttiva = true;

        for(int j = 0; j < 8; j++){

            if(!colonne[j])
                continue;
            int rigaInizio = righePartenza[j];

            for(int i = rigaInizio; i < 8; i++){
            	
            	if(livello == 2 && ostacoli[i][j]) {
            		continue;
            	}

                if(g[i][j] != null){

                    float target = i * dimensioneCella;

                    // faccio partire la gemma dall'alto SOLO UNA VOLTA

                    if(posY[i][j] <= target){
                        posY[i][j] = target + dimensioneCella * 8;
                    }

                    targetY[i][j] = target;

                }
            }
        }

    }
    // MOVIMENTO FLUIDO
    private void updatePos(float delta){

        float speed = 500f;
        
        boolean ancoraCadendo = false;

        for(int i=0;i<8;i++){

            for(int j=0;j<8;j++){

                if(posY[i][j] > targetY[i][j]){

                    posY[i][j] -= speed * delta;

                    if(posY[i][j] < targetY[i][j]){

                        posY[i][j] = targetY[i][j];
                    }else {
                    	ancoraCadendo = true; 
                    }
                }
            }
        }
    }
    @Override
    public void dispose(){
        for(Texture t:gemme){
            t.dispose();
        }
        gemmaSpeciale.dispose();
        ostacoloTexture.dispose();
        batch.dispose();
        font.dispose();
        shape.dispose();
    }
}