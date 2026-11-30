package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class BoiteSardine extends Projectile {

    public BoiteSardine(Point2D centreGontrand) {
        image = new Image("sardines.png");
        velocite = new Point2D(0, 0);
        taille = new Point2D(35, 29);
        acceleration = new Point2D(0, 0);
        position = new Point2D(centreGontrand.getX() + taille.getX() / 2, centreGontrand.getY() - taille.getY() / 2);
    }


    @Override
    protected void updatePhysique(double deltaTemps) {

        velocite = velocite.add(acceleration.multiply(deltaTemps));
        if (velocite.magnitude() > 400)

            // permet de garder sa direction grâce à la méthode normalize
            velocite = velocite.normalize().multiply((400));

        position = position.add(velocite.multiply(deltaTemps));
    }

}


