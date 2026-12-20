package Classes;

import javafx.animation.Animation;
import javafx.animation.Transition;
import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

// Trait courbe animé entre deux points du globe (départ -> arrivée).
public class FlightArc extends Group {

    private static final int NB_SEGMENTS = 40;

    private final Point3D[] points = new Point3D[NB_SEGMENTS + 1];
    private final Cylinder[] segments = new Cylinder[NB_SEGMENTS];

    private final Animation trace;

    public FlightArc(Point3D depart, Point3D arrivee) {
        this.setMouseTransparent(true); // le clic traverse le trait et touche la Terre

        calculerPoints(depart, arrivee);

        PhongMaterial orange = new PhongMaterial(Color.ORANGE);
        for (int i = 0; i < NB_SEGMENTS; i++) {
            segments[i] = creerSegment(points[i], points[i + 1]);
            segments[i].setMaterial(orange);
            segments[i].setVisible(false);
        }
        this.getChildren().addAll(segments);

        // le trait avance du point jaune vers le point rouge
        trace = new Transition() {
            {
                setCycleDuration(Duration.seconds(2));
            }

            @Override
            protected void interpolate(double t) {
                for (int i = 0; i < NB_SEGMENTS; i++) {
                    segments[i].setVisible(i < t * NB_SEGMENTS);
                }
            }
        };
    }

    public void play() {
        trace.play();
    }

    public void stop() {
        trace.stop();
    }

    // chemin le plus court sur la sphère avec une altitude maximale au milieu
    private void calculerPoints(Point3D depart, Point3D arrivee) {
        double R = depart.magnitude();
        Point3D a = depart.normalize();
        Point3D b = arrivee.normalize();
        double angle = Math.toRadians(a.angle(b));
        double hauteur = R * 0.25 * angle / Math.PI * 2; // plus le vol est long plus il monte

        for (int i = 0; i <= NB_SEGMENTS; i++) {
            double t = (double) i / NB_SEGMENTS;
            Point3D direction = a.multiply(Math.sin((1 - t) * angle))
                    .add(b.multiply(Math.sin(t * angle)))
                    .normalize();
            points[i] = direction.multiply(R + hauteur * Math.sin(Math.PI * t));
        }
    }

    // un cylindre javafx
    private Cylinder creerSegment(Point3D p1, Point3D p2) {
        Point3D diff = p2.subtract(p1);
        Point3D milieu = p1.midpoint(p2);

        Cylinder c = new Cylinder(0.6, diff.magnitude(), 6);
        c.setTranslateX(milieu.getX());
        c.setTranslateY(milieu.getY());
        c.setTranslateZ(milieu.getZ());

        Point3D axe = Rotate.Y_AXIS.crossProduct(diff);
        if (axe.magnitude() > 1e-9) {
            c.setRotationAxis(axe);
            c.setRotate(Rotate.Y_AXIS.angle(diff));
        }
        return c;
    }
}