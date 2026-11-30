package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class Gontrand extends ObjetDuJeu {

    private static int vie;
    private double tempsInvincible;
    private double tempsDepuisCollision;

    // cela permet d'éviter de recharger les images à chaque fois, pratique pour la mémoire
    private Image gontrandImmobile = new Image("gontrand.png");
    private Image gontrandAvance = new Image("gontrand-avant.png");
    private Image gontrandBlesse = new Image("gontrand-outch.png");

    public Gontrand(Point2D position, Point2D velocite, Point2D acceleration, Point2D taille) {
        this.position = position;
        this.velocite = velocite;
        this.acceleration = acceleration;
        this.taille = taille;
        this.image = new Image("gontrand.png");
        vie = 4;
        tempsInvincible = 0;
        tempsDepuisCollision = 0;
    }

    @Override
    public void update(double deltaTemps) {

        boolean estGauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean estDroite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean estHaut = Input.isKeyPressed(KeyCode.UP);
        boolean estBas = Input.isKeyPressed(KeyCode.DOWN);
        boolean estStableEnX = !(estDroite || estGauche);
        boolean estStableEnY = !(estHaut || estBas);

        acceleration = new Point2D(mouvementBidirectionnel(estGauche, estDroite),
                mouvementBidirectionnel(estHaut, estBas));

        velocite = new Point2D(velociteMax(velocite.getX()), velociteMax(velocite.getY()));

        if (estStableEnX && velocite.getX() > 1) {
            acceleration = new Point2D(-400, acceleration.getY());
        } else if (estStableEnX && velocite.getX() < -1) {
            acceleration = new Point2D(400, acceleration.getY());

            // permet à Gontrand d'arrêter le déplacement infinitésimale
        } else if (estStableEnX) {
            acceleration = new Point2D(0, acceleration.getY());
            velocite = new Point2D(0, velocite.getY());
        }


        if (estStableEnY && velocite.getY() > 1) {
            acceleration = new Point2D(acceleration.getX(), -400);
        }  else if (estStableEnY && velocite.getY() < -1) {
            acceleration = new Point2D(acceleration.getX(), 400);
        } else if(estStableEnY) {
            acceleration = new Point2D(acceleration.getX(), 0);
            velocite = new Point2D(velocite.getX(), 0);
        }


        // on rentre dans la boucle seulement si Gontrand a été touché
        if (tempsInvincible > 0) {
            tempsInvincible -= deltaTemps;

            if ((tempsDepuisCollision % 0.5) < 0.25) {
                image = gontrandBlesse;
            } else {
                image = null;
            }

            tempsDepuisCollision += deltaTemps;

        } else {

            if (!estDroite) {
                image = gontrandImmobile;
            } else {
                image = gontrandAvance;
            }
        }

        super.updatePhysique(deltaTemps);

    }

    protected double mouvementBidirectionnel(boolean deplacementSensNegatif, boolean deplacementSensPositif) {

        if (deplacementSensPositif) {
            return 1000;
        } else if (deplacementSensNegatif) {
            return -1000;
        } else {
            return 0;
        }

    }

    protected double velociteMax(double velocite) {
        if (velocite >= 0) {
            return Math.min(velocite, 300);
        } else {
            return Math.max(velocite, -300);
        }
    }


    public static void drawBarreDeVie(GraphicsContext context) {

        context.setStroke(Color.WHITE);
        context.strokeRect(10,10,150,35);
        context.setFill(Color.WHITE);
        double largeurEnFctVie = vie * 37.5;
        context.fillRect(10, 10, largeurEnFctVie, 35);
        context.drawImage(Partie.getImageProjectileActuel(),  170, 10);
    }


    @Override
    public boolean verifierCollision(ObjetDuJeu autre) {
        return super.verifierCollision(autre);
    }


    @Override
    public void dessinerRectangleDeCollision(GraphicsContext context, Camera camera) {
        super.dessinerRectangleDeCollision(context,camera);
    }

    public boolean estInvincible() {
        return tempsInvincible > 0;
    }

    public void perdreVie() {
       vie--;

       image = gontrandBlesse;
       tempsInvincible = 2;
    }

    public void perdreDeuxVies() {
        vie -= 2;

        image = new  Image("gontrand-outch.png");
        tempsInvincible = 2;
    }

    public int getVie() {
        return vie;
    }

    public static void setVie(int vie) {

        Gontrand.vie = Math.min(vie, 4);
    }

    public  Point2D getCentre () {
        return new Point2D(position.getX() + taille.getX()/2, position.getY() + taille.getY()/2);
    }

    public double getPositionX () {
        return position.getX();
    }


}