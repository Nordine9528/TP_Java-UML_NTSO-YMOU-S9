package Classes;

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

    public void displayRedSphere(Aeroport a) {
        this.getChildren().add(createSphere(a, Color.RED));
    }

    public void displayYellowBall(ArrayList<flight> vols) {
        // suppresion des spheres (jaunes) du precedent
        this.getChildren().removeAll(yellowBalls);
        yellowBalls.clear();

        // plusieurs vols peuvent partir du même aéroport : une seule boule par aéroport
        Set<Aeroport> departs = new HashSet<>(); // HashSet = liste qui se comporte comme un dict -> (a=1 ; b=2)
        for (flight f : vols) {
            if (departs.add(f.getDeparture())) {
                yellowBalls.add(createSphere(f.getDeparture(), Color.YELLOW));
            }
        }
        this.getChildren().addAll(yellowBalls);
    }
}
