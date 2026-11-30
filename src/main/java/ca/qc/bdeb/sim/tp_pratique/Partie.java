package ca.qc.bdeb.sim.tp_pratique;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.Random;

public class Partie {


    private boolean jeuEstTermine;
    private boolean jeuEstEnPause;
    private boolean estEnModeDebogage;
    private boolean toucheDEtaitEnfonce;
    private boolean toucheTEtaitEnfonce;
    private boolean toucheFEtaitEnfonce;
    private boolean touchePEtaitEnfonce;
    private boolean champElectriqueEstActif;
    private boolean barilEstUtilise;
    private boolean mannaEstUtilise;

    // cette déclaration de Gontrand permet d'y accéder dans la classe Camera, SANS créer objet Gontrand
    public static Gontrand gontrand;
    public static Image imageQuandGontrandTire = new Image("gontrand-boucheOuverte.png");

    private ArrayList<PoissonEnnemi> poissonsEnnemi;
    private ArrayList<Projectile> projectiles;
    private Manna manna;
    private static Image imageProjectileActuel;
    private int numeroProjectileDeGontrand;
    private Baril baril;
    private Camera camera;
    private int numeroDeNiveau;
    private static double tempsDepuisDebutNiveau;
    private static double tempsDepuisMortGontrand;
    private double tempsDepuisDernierGroupeDePoissons;
    private double tempsDepuisDernierTir;
    private static Color couleurFond;
    private ArrayList<Algue> algues;
    Random random = new Random();


    public Partie() {

        jeuEstTermine = false;
        jeuEstEnPause = false;
        estEnModeDebogage = false;
        toucheDEtaitEnfonce = false;
        toucheTEtaitEnfonce = false;
        toucheFEtaitEnfonce = false;
        touchePEtaitEnfonce = false;
        champElectriqueEstActif = false;
        barilEstUtilise = false;
        mannaEstUtilise = false;
        tempsDepuisDernierTir = 0.25;
        gontrand = new Gontrand(new Point2D(0, 200), new Point2D(0, 0), new Point2D(0, 0), new Point2D(102, 90));
        nouveauNiveau();

    }



    public void draw(GraphicsContext context) {

        dessinerFondEcran(context, algues);

        baril.draw(context, camera);
        manna.draw(context, camera);

        // ESSENTIEL: vu que c'est un canva, on dessine dans le bon ordre, pas par hasard


        // On rajoute la condition pour la pause pour ne pas avoir un double affichage de texte

        if (!jeuEstEnPause && tempsDepuisDebutNiveau <= 4) {
            context.setFont(Font.font("Purisa", 50));
            context.setFill(Color.WHITE);
            context.fillText("NIVEAU " + numeroDeNiveau, (MainJavaFX.w) / 2.0 - 100, (MainJavaFX.h) / 2.0);
        }

        // Ajout d'un bonus d'une image de Gontrand avec la bouche ouverte
        if (tempsDepuisDernierTir < 0.25) {
            gontrand.image = imageQuandGontrandTire;
        }

        for (PoissonEnnemi poissonEnnemi : poissonsEnnemi) {
            poissonEnnemi.draw(context, camera);
        }

        // Dessine Gontrand après les autres objets afin qu'il apparaisse par-dessus eux.
        gontrand.draw(context, camera);
        Gontrand.drawBarreDeVie(context);

        for (Projectile projectile : projectiles) {
            projectile.draw(context, camera);
        }

        // La dernière condition est essentielle pour éviter que le texte se superpose
        if (jeuEstTermine && tempsDepuisMortGontrand < 3 && !jeuEstEnPause) {

            context.setFont(Font.font("BOLD", 50));
            context.setFill(Color.DARKRED);
            context.fillText("FIN DE PARTIE", MainJavaFX.w / 2.0 - 150, (MainJavaFX.h) / 2.0);
        }

        if (jeuEstEnPause) {
            dessinerModePause(context);
        }

        if (estEnModeDebogage) {
            // On applique le principe de méthode dans une autre pour aérer le code et pas nuire à la compréhension
            dessinerDebogageDeToucheD(context);
        }

        if (champElectriqueEstActif) {
            afficherDebugChampElectrique(context);
        }



    }

    private static void dessinerModePause(GraphicsContext context) {
        context.setFill(Color.rgb(0,0,0,0.4));
        context.fillRect(0,0, MainJavaFX.w , MainJavaFX.h);

        context.setFill(Color.BLACK);
        context.setFont(Font.font("BOLD", 50));
        context.fillText("PAUSE", MainJavaFX.w / 2.0 - 65, (MainJavaFX.h) / 2.0);
    }

    public void update(double deltaTemps) {


        if (jeuEstTermine) {
            tempsDepuisMortGontrand += deltaTemps;
        }

        if (Input.isKeyPressed(KeyCode.P) && !touchePEtaitEnfonce) {
            jeuEstEnPause = !jeuEstEnPause;
        }
        touchePEtaitEnfonce = Input.isKeyPressed(KeyCode.P);

        if (jeuEstEnPause) {
            return;
        }

        switch (numeroProjectileDeGontrand) {
            case 0:
                imageProjectileActuel = new Image("etoile.png");
                break;

            case 1:
                imageProjectileActuel = new Image("hippocampe.png");
                break;

            default:
                imageProjectileActuel = new Image("sardines.png");
        }


        tempsDepuisDebutNiveau += deltaTemps;
        tempsDepuisDernierTir += deltaTemps;

        gontrand.update(deltaTemps);
        camera.update();

        baril.update(deltaTemps);


        if (barilEstUtilise) {

            // empêche le baril d'être réutilisé dans le même niveau
            baril.barilUtilise();
        } else {
            collisionGontrandAvecBaril();
        }

        if (mannaEstUtilise) {
            manna.mannaUtilise();
        } else {
            collisionGontrandEtManna();
        }

        arreteSiClampXY(gontrand);
        clampXY(gontrand);

        creerGroupePoissons(deltaTemps);

        for (PoissonEnnemi poissonEnnemi : poissonsEnnemi) {
            poissonEnnemi.update(deltaTemps);
        }

        enleverObjetsHorsEcran();

        if (gontrand.getDroite() >= camera.getLargeurNiveau()) {
            nouveauNiveau();
            barilEstUtilise = false;
            mannaEstUtilise = false;
        }

        gererTir();

        creerProjectiles(deltaTemps);

        manna.update(deltaTemps);

        collisionGontrandAvecPoisson();

        collisionProjectileAvecPoisson();

        verifierEtatDePartie();

        modeDebogage();

        if (Input.isKeyPressed(KeyCode.F) && !toucheFEtaitEnfonce) {
            champElectriqueEstActif = !champElectriqueEstActif;
        }
        toucheFEtaitEnfonce = Input.isKeyPressed(KeyCode.F);

    }

    private void creerGroupePoissons(double deltaTemps) {
        boolean creerPoisson = creerGroupeDePoissons(deltaTemps);
        if (creerPoisson) {
            int nombreDePoissons = random.nextInt(1, 5);
            for (int i = 0; i < nombreDePoissons; i++) {
                poissonsEnnemi.add(new PoissonEnnemi(numeroDeNiveau, camera));
            }
        }
    }

    private void creerProjectiles(double deltaTemps) {
        for (Projectile projectile : projectiles) {
            if (projectile instanceof EtoileDeMer || projectile instanceof Hippocampe) {
                projectile.update(deltaTemps);
            } else if (projectile instanceof BoiteSardine) {
                projectile.acceleration = calculerForceElectrique(poissonsEnnemi, projectile.getPosition());
                projectile.update(deltaTemps);
                rebondiSiClampY(projectile);
                clampY(projectile);
            }
        }
    }

    private void gererTir() {
        if (Input.isKeyPressed(KeyCode.SPACE) && tempsDepuisDernierTir >= 0.5) {

            tempsDepuisDernierTir = 0;

            if (numeroProjectileDeGontrand == 0) {
                projectiles.add(new EtoileDeMer(gontrand.getCentre()));
            } else if (numeroProjectileDeGontrand == 1) {
                int i = 0;
                while (i < 3) {
                    i++;
                    projectiles.add(new Hippocampe(gontrand.getCentre()));
                }
            } else if (numeroProjectileDeGontrand == 2) {
                projectiles.add(new BoiteSardine(gontrand.getCentre()));
            }
        }
    }

    public boolean creerGroupeDePoissons(double deltaTemps) {

        double tempsEntreGroupePoissons;

        tempsDepuisDernierGroupeDePoissons += deltaTemps;
        tempsEntreGroupePoissons = 0.75 + 1 / Math.sqrt(numeroDeNiveau);

        if (tempsDepuisDernierGroupeDePoissons >= tempsEntreGroupePoissons) {
            tempsDepuisDernierGroupeDePoissons = 0;
            return true;

        }
        return false;

    }

    public void collisionGontrandAvecPoisson() {
        for (PoissonEnnemi poisson : poissonsEnnemi) {
            if (gontrand.verifierCollision(poisson) && !gontrand.estInvincible()) {

                // Avec le concept de l'héritage, PoissonOr est un PoissonEnnemi, permet utilisation du instanceof
                if (poisson instanceof PoissonOr) {
                    gontrand.perdreDeuxVies();

                } else {
                    gontrand.perdreVie();
                }
            }
        }

    }

    public void collisionProjectileAvecPoisson() {
        for (int i = poissonsEnnemi.size() - 1; i >= 0; i--) {
            PoissonEnnemi poisson = poissonsEnnemi.get(i);
            for (Projectile projectile : projectiles) {
                if (projectile.verifierCollision(poisson)) {

                    // vu qu'on le remove, il ne fait plus partie du ArrayList qu'on draw constamment = disparait
                    poissonsEnnemi.remove(poisson);
                }
            }
        }

    }

    public void collisionGontrandAvecBaril() {

        int ancienProjectile = numeroProjectileDeGontrand;
        if (gontrand.verifierCollision(baril)) {

            barilEstUtilise = true;

            do {
                numeroProjectileDeGontrand = random.nextInt(3);

            // généré un random projectiles parmi les projectiles que Gontrand n'a pas présentement
            } while (numeroProjectileDeGontrand == ancienProjectile);

        }
    }

    public void collisionGontrandEtManna() {
        if (gontrand.verifierCollision(manna)) {
            Gontrand.setVie(gontrand.getVie() + 1);
            mannaEstUtilise = true;
        }

    }

    private void rebondiSiClampY(ObjetDuJeu objetDuJeu) {
        boolean estClampY = Math.clamp(objetDuJeu.position.getY(), 0, MainJavaFX.h - objetDuJeu.getTaille().getY()) != objetDuJeu.position.getY();
        if (estClampY){
            objetDuJeu.velocite = new Point2D(objetDuJeu.velocite.getX(), objetDuJeu.velocite.getY() * -1);
        }
    }

    public void enleverObjetsHorsEcran() {
        double cameraEnX = camera.getPositionCamera().getX();
        for (int i = poissonsEnnemi.size() - 1; i >= 0; i--) {
            PoissonEnnemi poisson = poissonsEnnemi.get(i);
            if (poisson.getDroite() - cameraEnX < 0 || poisson.getBas() < 0 || poisson.getHaut() > MainJavaFX.h) {
                poissonsEnnemi.remove(poisson);
            }
        }

        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            if (projectile.getGauche() - cameraEnX > MainJavaFX.w || projectile.getDroite() - cameraEnX < 0 || projectile.getBas() < 0 || projectile.getHaut() > MainJavaFX.h) {
                projectiles.remove(projectile);
            }
        }
    }

    private void clampXY(ObjetDuJeu objetDuJeu) {
        objetDuJeu.position = new Point2D(Math.clamp(
                objetDuJeu.position.getX(),
                camera.getPositionCamera().getX(),
                camera.getLargeurNiveau() - objetDuJeu.getTaille().getX()
        ),
                Math.clamp(
                        objetDuJeu.position.getY(),
                        0,
                        MainJavaFX.h - objetDuJeu.getTaille().getY()
                )
        );
    }

    private void clampY(ObjetDuJeu objetDuJeu) {
        objetDuJeu.position = new Point2D(objetDuJeu.position.getX(),
                Math.clamp(objetDuJeu.position.getY(),
                0,
                MainJavaFX.h - objetDuJeu.getTaille().getY()
        ));
    }

    private void arreteSiClampXY(ObjetDuJeu objetDuJeu) {
        boolean estClampX = Math.clamp(objetDuJeu.position.getX(), camera.getPositionCamera().getX(), camera.getLargeurNiveau() - gontrand.getTaille().getX()) != gontrand.position.getX();
        boolean estClampY = Math.clamp(objetDuJeu.position.getY(), camera.getPositionCamera().getY(), camera.getLargeurNiveau() - gontrand.getTaille().getY()) != gontrand.position.getY();

        if (estClampY) objetDuJeu.velocite = new Point2D(objetDuJeu.velocite.getX(), 0);
        if (estClampX) objetDuJeu.velocite = new Point2D(0, objetDuJeu.velocite.getY());

    }

    private void nouveauNiveau() {
        gontrand.position = new Point2D(0, 200);
        camera = new Camera();
        tempsDepuisDebutNiveau = 0;
        tempsDepuisMortGontrand = 0;
        numeroDeNiveau++;
        algues = positionAlgues();
        couleurFond = Color.hsb(random.nextInt(190, 270), 0.84, 1.00);
        poissonsEnnemi = new ArrayList<>(numeroDeNiveau);
        PoissonOr poissonOr = new PoissonOr();
        poissonsEnnemi.add(poissonOr);
        projectiles = new ArrayList<>();
        manna = new Manna();
        baril = new Baril();

    }

    private ArrayList<Algue> positionAlgues() {


        Image[] imagesDecor = {
                new Image("decor1.png"),
                new Image("decor2.png"),
                new Image("decor3.png"),
                new Image("decor4.png"),
                new Image("decor5.png"),
                new Image("decor6.png"),

        };


        int position = 0;

        ArrayList<Algue> algues = new ArrayList<>();

        while (position < MainJavaFX.w * 8) {
            algues.add(new Algue(position, imagesDecor[random.nextInt(imagesDecor.length)]));
            position += 80 + random.nextInt(50, 101);
        }
        return algues;

    }

    public boolean verifierEtatDePartie() {
        if (gontrand.getVie() == 0) {
            jeuEstTermine = true;
        }
        return jeuEstTermine;
    }

    private void dessinerFondEcran(GraphicsContext context, ArrayList<Algue> algues) {

        context.setFill(couleurFond);
        context.fillRect(0, 0, MainJavaFX.w, MainJavaFX.h);

        for (Algue a : algues) {
            a.draw(context, camera);
        }


    }

    public Point2D calculerChampElectrique(ArrayList<PoissonEnnemi> poissons, Point2D point) {

        Point2D champElectrique = new Point2D(0, 0);

        double k = 200;
        double absQPoisson = 900; //car tous les poissons ennemis ont une charge de -900

        for (PoissonEnnemi poisson : poissons) {

            Point2D posPoisson = poisson.getCentre();

            double distance = (posPoisson.distance(point));
            distance = Math.max(distance, 1); // Limite la distance à au moins 1 pixel.

            Point2D direction = posPoisson.subtract(point).normalize();

            double moduleChampE = (k * absQPoisson) / Math.pow(distance, 2);
            Point2D champUnPoisson = direction.multiply(moduleChampE);

            champElectrique = champElectrique.add(champUnPoisson);
        }

        return champElectrique;
    }

    public Point2D calculerForceElectrique(ArrayList<PoissonEnnemi> poissons, Point2D point) {
        double qSardine = 900; //Car la charge d'une boite de sardine est toujours de 900


        return calculerChampElectrique(poissons, point).multiply(qSardine);   // c'est la forceE
    }

    private void afficherDebugChampElectrique(GraphicsContext context) {
        for (double x = 0; x < MainJavaFX.w; x += 50) {
            for (double y = 0; y < MainJavaFX.h; y += 50) {
                var positionMonde = new Point2D(x, y);
                var positionEcran = positionMonde.add(camera.getPositionCamera());
                System.out.println(positionEcran);
                // TODO: Seulement faire ça si la position (x, y) est visible dans l'écran
                Point2D force = calculerChampElectrique(poissonsEnnemi, positionEcran);
                UtilitairesDessins.dessinerVecteurForce(positionMonde, force, context);
            }
        }
    }

    public void modeDebogage() {

        //Sauter un niveau

        if (Input.isKeyPressed(KeyCode.T) && !toucheTEtaitEnfonce) {
            nouveauNiveau();
        }
        toucheTEtaitEnfonce = Input.isKeyPressed(KeyCode.T);

        //Redonner un maximum de vies à Gontrand

        if (Input.isKeyPressed(KeyCode.R)) {
            Gontrand.setVie(4);
        }

        //Donner les sardines comme projectile

        if (Input.isKeyPressed(KeyCode.E)) {
            numeroProjectileDeGontrand = 2;
        }

        //Donner les hippocampes comme projectile

        if (Input.isKeyPressed(KeyCode.W)) {
            numeroProjectileDeGontrand = 1;
        }

        //Donner l'étoile de mer comme projectile

        if (Input.isKeyPressed(KeyCode.Q)) {
            numeroProjectileDeGontrand = 0;
        }

        if (Input.isKeyPressed(KeyCode.D) && !toucheDEtaitEnfonce) {
            estEnModeDebogage = !estEnModeDebogage;

        }
        toucheDEtaitEnfonce = Input.isKeyPressed(KeyCode.D);

    }

    public void dessinerDebogageDeToucheD(GraphicsContext context) {


        // afficher les statistiques par rapport au jeu
        context.setFill(Color.WHITE);
        context.setFont(Font.font("Arial", 12));
        context.fillText("NB Poissons: " + poissonsEnnemi.size(), 10, 60);
        context.fillText("NB Projectiles: " + projectiles.size(), 10, 75);
        context.fillText("Position Gontrand: " + ((gontrand.getPositionX() / (MainJavaFX.w * 8)) * 100) + "%", 10, 90);

        // afficher les rectangles de collisions des objets du jeu
        gontrand.dessinerRectangleDeCollision(context, camera);

        for (PoissonEnnemi poisson : poissonsEnnemi) {
            poisson.dessinerRectangleDeCollision(context, camera);
        }

        for (Projectile projectile : projectiles) {
            projectile.dessinerRectangleDeCollision(context, camera);
        }

        manna.dessinerRectangleDeCollision(context, camera);
        baril.dessinerRectangleDeCollision(context, camera);

        // afficher la ligne rouge de la caméra
        camera.afficherLigneCamera(context);

        }

    public static double getTempsDepuisDebutNiveau() {
        return tempsDepuisDebutNiveau;
    }

    public static double getTempsDepuisMortGontrand() {
        return tempsDepuisMortGontrand;
    }

    public static Image getImageProjectileActuel() {
        return imageProjectileActuel;
    }
}
