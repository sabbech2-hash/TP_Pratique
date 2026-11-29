package ca.qc.bdeb.sim.tp_pratique;

import javafx.scene.canvas.GraphicsContext;

public abstract class Projectile extends ObjetDuJeu {


    @Override
    public void update(double deltaTemps) {
        super.update(deltaTemps);
    }

    @Override
    public boolean verifierCollision(ObjetDuJeu autre) {
        return super.verifierCollision(autre);
    }

    @Override
    public void dessinerRectangleDeCollision(GraphicsContext context, Camera camera) {
        super.dessinerRectangleDeCollision(context, camera);
    }

}
