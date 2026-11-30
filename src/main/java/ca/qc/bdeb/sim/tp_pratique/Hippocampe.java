package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class Hippocampe extends Projectile {

    Random rand = new Random();
    private final boolean estPositif = rand.nextBoolean();
    private double amplitudeSinus = rand.nextDouble(30, 60);
    private final double tempsOscillation = rand.nextDouble(1, 3);

    private final Point2D centreGontrand1;

    private double tempsDepuisCreationProjectile = 0;

    public Hippocampe(Point2D centreGontrand) {

        // car on ne peut pas recupérer directement sans instancier, mais on veut éviter l'instanciation d'un attribut de plus
        centreGontrand1 = centreGontrand;
        image = new Image("hippocampe.png");
        taille = new Point2D(20, 36);
        velocite = new Point2D(500, 0);
        position = new Point2D(centreGontrand.getX() + taille.getX() / 2, centreGontrand.getY() - centreGontrand1.getY());

        if (!estPositif) {
            amplitudeSinus = -amplitudeSinus;
        }

        acceleration = new Point2D(0, 0);

    }

    @Override
    public void update(double deltaTemps) {

        tempsDepuisCreationProjectile += deltaTemps;

        super.update(deltaTemps);

        position = new Point2D(position.getX(), amplitudeSinus * Math.sin((2 * Math.PI * tempsDepuisCreationProjectile) / (tempsOscillation)) + centreGontrand1.getY());
    }

}