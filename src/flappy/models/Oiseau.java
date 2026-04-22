package flappy.models;

import flappy.Principal;
import flappy.utils.Utils;

import java.awt.*;

public class Oiseau extends Sprite{

    protected float gravite = 1.0f;

    protected int vitesseX = 0;

    public Oiseau() {
        largeur = 50;
    }

    public void deplacement(){
        this.y += gravite;
        this.gravite += 0.2;
        this.x += vitesseX;
    }

    public void dessiner(Graphics2D dessin){
        dessin.setColor(Color.red);
        dessin.fillOval(x,y, largeur, largeur);
    }



    public void saut(){
       this.gravite = -5;
    }

    public float getGravite() {
        return gravite;
    }

    public void setGravite(float gravite) {
        this.gravite = gravite;
    }

    // partie deplacement de oiseau

    public void allerDroite(){
        vitesseX = 4;
    }

    public void allerGauche(){
        vitesseX = -4;
    }

    public void stopperX(){
        vitesseX = 0;
    }
}
