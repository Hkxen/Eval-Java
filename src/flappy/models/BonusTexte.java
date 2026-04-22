package flappy.models;

import java.awt.*;

public class BonusTexte {

    private int x;
    private int y;
    private int duree;
    private String texte;

    public BonusTexte(int x, int y, String texte){
        this.x = x;
        this.y = y;
        this.texte = texte;
        this.duree = 180;
    }

    public void dessiner(Graphics2D dessin){
        dessin.setColor(Color.WHITE);
        dessin.setFont(new Font("Arial", Font.BOLD, 20));
        dessin.drawString(texte, x, y);
        duree--;
    }

    public boolean estTermine() {
        return duree <= 0;
    }
}