package flappy;

import flappy.models.Bonus;
import flappy.models.Nuage;
import flappy.models.Oiseau;
import flappy.models.Tuyau;
import flappy.utils.Utils;
import flappy.models.BonusTexte;
import flappy.models.Projectile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class Principal extends Canvas implements KeyListener, MouseListener {

    public static final int LARGEUR = 800;
    public static final int HAUTEUR = 600;

    private JFrame fenetre = new JFrame();
    private Oiseau oiseau;
    private Tuyau tuyau;
    private Nuage[] nuages = new Nuage[10];
    private ArrayList<Bonus> listeBonus = new ArrayList<>();
    
    //texte pour le bonus
    private ArrayList<BonusTexte> listePopups = new ArrayList<>();

    //champs projectiles
    private ArrayList<Projectile> listeProjectiles = new ArrayList<>();
    private int cooldownTir = 0;

    private boolean pause = false;
    private int score = 0;
    private int iteration = 0;

    public Principal() throws InterruptedException {


        fenetre.setSize(LARGEUR, HAUTEUR);

        this.setSize(LARGEUR, HAUTEUR);
        this.setBounds(0, 0, LARGEUR, HAUTEUR);

        //addEventListener("click", () => console.log("coucou") )
        fenetre.addKeyListener(this);

        // ecouteur pour projectiles
        fenetre.addMouseListener(this);
        this.addMouseListener(this);

        JPanel panel = new JPanel();
        panel.add(this);
        fenetre.setContentPane(panel);

        fenetre.requestFocus();
        this.setFocusable(false);

        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        fenetre.setIgnoreRepaint(true);
        fenetre.setResizable(false);

        fenetre.pack();

        fenetre.setVisible(true);

        this.createBufferStrategy(2);

        for(int i = 0 ; i < nuages.length ; i++) {
            nuages[i] = new Nuage();
        }

        demarrer();
    }

    public void reset() {

        pause = false;

        oiseau = new Oiseau();
        oiseau.setX(200);
        oiseau.setY(200);

        tuyau = new Tuyau();
        tuyau.setX(LARGEUR);
        tuyau.setY(300);

        score = 0;

        //on clear la liste bonus et popupsTermines
        listeBonus.clear();
        listePopups.clear();

        //on clear les projectiles
        listeProjectiles.clear();
        cooldownTir = 0;

        for(Nuage nuage : nuages) {
            nuage.setX(Utils.aleatoire(0, LARGEUR));
            nuage.setY(Utils.aleatoire(0, HAUTEUR - 200));
            nuage.setLargeur(Utils.aleatoire(30,200));
        }
    }

    public void demarrer() throws InterruptedException {

        reset();

        while(true) {

            if(!pause) {

                score++;
                iteration ++;

                Graphics2D dessin = (Graphics2D) this.getBufferStrategy().getDrawGraphics();

                //---- fond ----

                dessin.setColor(Color.CYAN);
                dessin.fillRect(0, 0, LARGEUR, HAUTEUR);

                //---- nuages ----

                for(Nuage nuage : nuages) {
                    nuage.deplacement();
                    nuage.dessiner(dessin);
                }

                //---- bonus ----

                //on fait apparaitre un bonus toutes les 2 secondes
                if(iteration % 120 == 0) {
                    listeBonus.add(new Bonus());
                }

                //pour eviter de supprimer des element alors que l'on parcourt la liste
                //on créait une liste vide qui va stocker les bonus touche, puis on les supprimera
                ArrayList<Bonus> bonusTouche = new ArrayList<>();

                for(Bonus bonus : listeBonus) {
                    bonus.deplacement();
                    bonus.dessiner(dessin);

                    // ajoute texte bonus +200
                    if(oiseau.testCollision(bonus)) {
                        score+= 200;
                        listePopups.add(new BonusTexte(bonus.getX(), bonus.getY(), "+ 200"));
                        bonusTouche.add(bonus);
                    }
                }

                //on supprime tous les bonus touche et le message bonus
                for(Bonus bonus : bonusTouche) {
                    listeBonus.remove(bonus);
                }

                ArrayList<BonusTexte> popupsTermines = new ArrayList<>();
                for(BonusTexte popup : listePopups) {
                    popup.dessiner(dessin);
                    if(popup.estTermine()) { 
                        popupsTermines.add(popup);
                    }
                }

                listePopups.removeAll(popupsTermines);

                //---- oiseau ----

                oiseau.deplacement();
                oiseau.dessiner(dessin);

                //---- projectiles -----
                if(cooldownTir > 0 ) cooldownTir--;

                ArrayList<Projectile> projectilesHorsEcran = new ArrayList<>();
                for(Projectile p : listeProjectiles) {
                    p.deplacement();
                    p.dessiner(dessin);
                    if(p.getX() > LARGEUR){
                        projectilesHorsEcran.add(p);
                    }
                    // collision du projectile avec tuyau
                    if (tuyau.testCollision(p)) {
                        projectilesHorsEcran.add(p);
                        if(tuyau.recevoirCoup()) {
                            tuyau.setX(-tuyau.getLargeur()); //negatif pour pousser hors ecran
                        }
                    }
                }
                listeProjectiles.removeAll(projectilesHorsEcran);

                //---- tuyau ----

                tuyau.deplacement();
                tuyau.dessiner(dessin);

                if (tuyau.testCollision(oiseau) || oiseau.getY() > HAUTEUR - 50) {
                    pause = true;
                }

                //---- UI ----

                dessin.setColor(Color.BLACK);
                dessin.setFont(new Font("Arial", Font.BOLD, 20));
                dessin.drawString("score " + score, LARGEUR - 200, 20);

                //enregistrement du dessin
                dessin.dispose();
                //on switch du buffer d'affichage au buffer de preparation
                this.getBufferStrategy().show();


            }

            Thread.sleep(1000 / 60);
        }
    }

    public static void main(String[] args) throws InterruptedException {

        new Principal();

    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    // on ecoute si les fleches sont cliquées et on appele a oiseau
    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_RIGHT){
            oiseau.allerDroite();
        }
        if(e.getKeyCode() == KeyEvent.VK_LEFT){
            oiseau.allerGauche();
        }
    }

    // key release pour stopper oiseau
    @Override
    public void keyReleased(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_SPACE) {

            if(pause) {
                reset();
            } else {
                oiseau.saut();
            }
        }
        if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT){
            oiseau.stopperX();
        }
    }

    // on ajoute mouse listener pour le projectiles, cd en fps
    @Override
    public void mouseClicked(MouseEvent e) {
        if(!pause && cooldownTir == 0){
            listeProjectiles.add(new Projectile(oiseau.getX(), oiseau.getY()));
            cooldownTir = 30; 
        }
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
