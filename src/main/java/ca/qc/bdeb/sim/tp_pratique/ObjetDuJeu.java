package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class ObjetDuJeu {

    //c'est le concept de l'héritage qui nous permet de bien modéliser nos objets du jeu
    //et d'éviter le copie-colle de code redondant

    protected Point2D position;
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;
    protected Image image;

    public void update(double deltaTemps) {

        updatePhysique(deltaTemps);   // updatera dépendamment de l'objet

    }

    protected void updatePhysique (double deltaTemps) {

        // puisque la physique s'applique à tout objet, cette méthode n'a pas besoin d'être changé

        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));

    }

    public void draw(GraphicsContext context, Camera camera){

        Point2D positionEcran = camera.coordoEcran(position);

        // image d'objet du jeu

        context.drawImage(
                image,
                positionEcran.getX(),
                positionEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }


    // commune à tous les objets (rectangles), permet donc d'éviter le copie-colle de code
    public boolean verifierCollision(ObjetDuJeu autre) {

        boolean estEnCollison;

        if (getBas() < autre.getHaut() || getHaut() > autre.getBas() || getDroite() < autre.getGauche() || getGauche() > autre.getDroite()) {
           estEnCollison = false;
        } else {
           estEnCollison = true;
        }

       return estEnCollison;
    }

    public void dessinerRectangleDeCollision (GraphicsContext context, Camera camera) {

        Point2D positionEcran = camera.coordoEcran(position);

        context.setStroke(Color.YELLOW);
        context.setLineWidth(3);
        context.strokeRect(positionEcran.getX(), positionEcran.getY(), taille.getX(), taille.getY());

    }

    public Point2D getTaille() {
        return taille;
    }

    public Point2D getPosition() {
        return position;
    }

    public double getHaut() {
        return position.getY();
    }

    public double getBas() {
        return position.getY() + taille.getY();
    }

    public double getGauche() {
        return position.getX();
    }

    public double getDroite() {
        return position.getX() + taille.getX();
    }

    public Point2D getCentre() {
        double enX = position.getX() + taille.getX()/2;
        double enY = position.getY() + taille.getY()/2;
        return new Point2D(enX , enY);
    }
}