package Classes;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.Box;
import javafx.scene.image.Image;
import javafx.scene.paint.PhongMaterial;

import javafx.scene.transform.Rotate;
import javafx.animation.AnimationTimer;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javafx.scene.paint.Color;

public class Earth extends Group {

    private final Sphere sph;
    private final Box cube;
    private final Rotate ry = new Rotate(0, Rotate.Y_AXIS);

    // boules jaunes actuellement affichées
    private final ArrayList<Sphere> yellowBalls = new ArrayList<>();

    // traits animés actuellement affichés
    private final ArrayList<FlightArc> arcs = new ArrayList<>();

    // boule rouge de l'aéroport sélectionné
    private Sphere redBall;

    public Earth() {
        sph = new Sphere(300);
        cube = new Box(200, 200, 200);

        try
        {
            FileInputStream fis = new FileInputStream("src/data/Image_Terre.png");
            PhongMaterial earthMaterial = new PhongMaterial();
            earthMaterial.setDiffuseMap(new Image(fis,4096,2048,true,true));
            sph.setMaterial(earthMaterial);
            //cube.setMaterial(earthMaterial);
        } catch (Exception e) {
            System.out.println("Image introuvable");
            e.printStackTrace();
        }

        this.getChildren().add(sph);
        //this.getChildren().add(cube);

        //rotation de la terre vers la gauche, pour changer le sens il faut rajouter un - dans le setAngle
        this.getTransforms().add(ry);

        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long time) {
                ry.setAngle((time / 1_000_000_000.0) * 360 / 60);
            }
        };
        animationTimer.start();
    }

    public Sphere createSphere(Aeroport a, Color color) {
        double R = 300;
        // double lat = Math.toRadians(a.getLatitude());
        // double lon = Math.toRadians(a.getLongitude());

        // conversion de la latitude en angle géometrique avec a sin
        // parce que le point placé est décalé à la verticale par rapport au clique réel
        double lat = Math.asin(a.getLatitude() / 90.0);
        double lon = Math.toRadians(a.getLongitude());

        Sphere s = new Sphere(2);
        s.setMaterial(new PhongMaterial(color));
        s.setMouseTransparent(true); // le clic traverse la boule et touche la Terre
        s.setTranslateX(R * Math.cos(lat) * Math.sin(lon));
        s.setTranslateY(-R * Math.sin(lat));
        s.setTranslateZ(-R * Math.cos(lat) * Math.cos(lon));
        return s;
    }

    private Point3D position(Sphere s) {
        return new Point3D(s.getTranslateX(), s.getTranslateY(), s.getTranslateZ());
    }

    // supprime les boules jaunes et les traits de l'aéroport précédent
    private void clearFlights() {
        for (FlightArc arc : arcs) {
            arc.stop();
        }
        this.getChildren().removeAll(arcs);
        this.getChildren().removeAll(yellowBalls);
        arcs.clear();
        yellowBalls.clear();
    }

    public void displayRedSphere(Aeroport a) {
        clearFlights();
        this.getChildren().remove(redBall);
        redBall = createSphere(a, Color.RED);
        this.getChildren().add(redBall);
    }

    public void displayYellowBall(ArrayList<flight> vols) {
        clearFlights();


        Set<Aeroport> departs = new HashSet<>();
        for (flight f : vols) {
            if (departs.add(f.getDeparture()) && f.getDeparture() != f.getArrival()) {
                Sphere depart = createSphere(f.getDeparture(), Color.YELLOW);
                Sphere arrivee = createSphere(f.getArrival(), Color.RED);
                yellowBalls.add(depart);
                arcs.add(new FlightArc(position(depart), position(arrivee)));
            }
        }
        this.getChildren().addAll(yellowBalls);
        this.getChildren().addAll(arcs);

        for (FlightArc arc : arcs) {
            arc.play();
        }
    }
}