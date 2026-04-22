package flappy.models;

import java.awt.*;

public class Projectile extends Sprite {
    
    public Projectile(int x, int y) {
        this.x = x;
        this.y = y;
        this.largeur = 10;
    }

    @Override
    public void deplacement(){
        x += 10;
    }

    @Override
    public void dessiner(Graphics2D dessin){
        dessin.setColor(Color.RED);
        dessin.fillOval(x, y, largeur, largeur);
    }
}