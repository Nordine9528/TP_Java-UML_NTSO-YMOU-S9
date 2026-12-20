package Classes;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;

import javafx.scene.input.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.PerspectiveCamera;

import javafx.geometry.Point2D;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Interface extends Application {
    private double mousePosX;
    private double mousePosY;

    private final double zoom = 20;

    private final World w = new World ("src/data/airport-codes_no_comma.csv");

    private final Map<String, ArrayList<flight>> volsParAeroport = new HashMap<>();
    // dict "IATA" : liste des vols

    // runnable r -> un seul thread pour un appel api
    private final ExecutorService apiThread = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "api-aviationstack");
        t.setDaemon(true); // le programme se ferme bien avec la fenêtre
        return t;
    });

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Hello world");

        Earth root = new Earth();
        Pane pane = new Pane(root);
        pane.setPickOnBounds(false);
        Scene theScene = new Scene(pane, 1000, 700, true);

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-1000);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        camera.setFieldOfView(35);
        theScene.setCamera(camera);

        theScene.addEventHandler(MouseEvent.ANY, event -> {
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }
            if (event.getEventType() == MouseEvent.MOUSE_DRAGGED) {
                double deltaY = event.getSceneY() - mousePosY;
                camera.setTranslateZ(camera.getTranslateZ() - deltaY);
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }

            if (event.getButton() == MouseButton.SECONDARY
                    && event.getEventType() == MouseEvent.MOUSE_PRESSED) {
                PickResult pickResult = event.getPickResult();
                Point2D texCoord = pickResult.getIntersectedTexCoord();

                if (texCoord != null) {
                    double lat = 180 * (0.5 - texCoord.getY());
                    double lon = 360 * (texCoord.getX() - 0.5);

                    Aeroport nearest = w.findNearestAirport(lon, lat);
                    root.displayRedSphere(nearest);
                    apiThread.submit(() -> chargerArrivees(nearest, root));
                }
            }
        });

        theScene.addEventHandler(KeyEvent.ANY, event -> {
            if (event.getEventType() == KeyEvent.KEY_PRESSED) {
                if(event.getCode() == KeyCode.Z){
                    camera.setTranslateZ(camera.getTranslateZ() + zoom);
                    if (camera.getTranslateZ() > -400) camera.setTranslateZ(-400);
                }
                else if(event.getCode() == KeyCode.S){
                    camera.setTranslateZ(camera.getTranslateZ() - zoom);
                    if (camera.getTranslateZ() < -1200) camera.setTranslateZ(-1200);

                }
            }
        });

        primaryStage.setScene(theScene);
        primaryStage.show();
    }

    private void chargerArrivees(Aeroport a, Earth earth) {
        String iata = a.getIATA();
        try {
            ArrayList<flight> vols = volsParAeroport.get(iata);

            if (vols == null) {
                AviationStackClient api = new AviationStackClient(System.getenv("AVIATIONSTACK_KEY"));
                vols = new JsonFlightFiller(api.getArrivals(iata), w).getList();
                volsParAeroport.put(iata, vols);
            }

            afficherConsole(a, vols);

            ArrayList<flight> volsAffiches = vols;
            Platform.runLater(() -> earth.displayYellowBall(volsAffiches));
        }
        catch (Exception e) {
            System.out.println("Impossible de recuperer les vols vers " + iata + " : " + e.getMessage());
        }
    }

    // affiche l'aéroport d'arrivée, puis les vols regroupés par aéroport de départ
    private void afficherConsole(Aeroport arrivee, ArrayList<flight> vols) {
        String ligne = "-".repeat(70);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM HH:mm");

        System.out.println();
        System.out.println(ligne);
        System.out.println("AEROPORT D'ARRIVEE : " + arrivee.getName() + " (" + arrivee.getIATA() + ")");
        System.out.println("Pays : " + arrivee.getCountry()
                + " | Latitude : " + arrivee.getLatitude()
                + " | Longitude : " + arrivee.getLongitude());
        System.out.println(ligne);

        // LinkedHashMap = dict qui garde l'ordre d'ajout
        Map<Aeroport, ArrayList<flight>> parDepart = new LinkedHashMap<>();
        for (flight f : vols) {
            parDepart.computeIfAbsent(f.getDeparture(), k -> new ArrayList<>()).add(f);
        }

        System.out.println("AEROPORTS DE DEPART : " + parDepart.size() + " (" + vols.size() + " vols)");

        for (Map.Entry<Aeroport, ArrayList<flight>> e : parDepart.entrySet()) {
            Aeroport depart = e.getKey();
            System.out.println();
            System.out.println(depart.getIATA() + " - " + depart.getName() + " (" + depart.getCountry() + ")");
            for (flight f : e.getValue()) {
                System.out.printf("    %-8s %-32s %s -> %s%n",
                        f.getAirLineCode() + f.getNumber(),
                        f.getAirLineName(),
                        f.getDepartureTime().format(format),
                        f.getArrivalTime().format(format));
            }
        }
        System.out.println(ligne);
    }
}