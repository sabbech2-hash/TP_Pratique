package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.*;

public class Camera {
    private Point2D positionCamera;
    private final double limiteMax;
    private final double limiteMin;
    private final double largeurNiveau;

    public Camera(){
        positionCamera = new Point2D(0,0);
        limiteMax = (double) MainJavaFX.w / 5;
        limiteMin = 0.0;
        largeurNiveau = MainJavaFX.w * 8;
    }

    public Point2D coordoEcran(Point2D positionMonde) {
        return positionMonde.subtract(positionCamera);
    }

    public void update () {

        if (Partie.gontrand.getPosition().getX() - positionCamera.getX() > limiteMax) {
            positionCamera = new Point2D(Partie.gontrand.getPosition().getX() - limiteMax, positionCamera.getY());
        }

        // La caméra ne peut jamais reculer
        // et ne peut jamais dépasser la fin du niveau (8*w)
        positionCamera = new Point2D(Math.max(limiteMin, Math.min(positionCamera.getX(), largeurNiveau - MainJavaFX.w)), positionCamera.getY());

    }

    public void afficherLigneCamera (GraphicsContext context) {

        context.setStroke(Color.RED);
        context.setLineWidth(4);
        context.strokeLine(MainJavaFX.w * 0.2, 0, MainJavaFX.w * 0.2, MainJavaFX.h);
    }

    public double getLargeurNiveau() {
        return largeurNiveau;
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }
}