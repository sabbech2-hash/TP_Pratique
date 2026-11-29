package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class EtoileDeMer extends Projectile {

    public EtoileDeMer(Point2D centreGontrand) {
        image = new Image("etoile.png");
        velocite = new Point2D(800, 0);
        taille = new Point2D(36, 35);
        acceleration = new Point2D(0, 0);
        position = new Point2D(centreGontrand.getX() + taille.getX() / 2, centreGontrand.getY() - taille.getY() / 2);

    }

}