package Classes;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;

import javafx.scene.input.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.PerspectiveCamera;

import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.HashMap;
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
        return t;
    });

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Hello world");

        Earth root = new Earth();
        Pane pane = new Pane(root);
        pane.setPickOnBounds(false);
        Scene theScene = new Scene(pane, 600, 400, true);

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
                System.out.println("Clicked on : (" + event.getSceneX() + ", " + event.getSceneY() + ")");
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
                System.out.println("Noeud touché: " + pickResult.getIntersectedNode());
                Point2D texCoord = pickResult.getIntersectedTexCoord();
                System.out.println("texCoord: " + texCoord);

                if (texCoord != null) {
                    double lat = 180 * (0.5 - texCoord.getY());
                    double lon = 360 * (texCoord.getX() - 0.5);
                    System.out.println("Latitude: " + lat + ", Longitude: " + lon);

                    Aeroport nearest = w.findNearestAirport(lon, lat);
                    System.out.println(nearest);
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
                System.out.println("Api requests: LANDING AT" + iata);
                AviationStackClient api = new AviationStackClient(System.getenv("AVIATIONSTACK_KEY"));
                vols = new JsonFlightFiller(api.getArrivals(iata), w).getList();
                volsParAeroport.put(iata, vols);
            }

            System.out.println(vols.size() + "DEPARTURES TO " + a.getName() + " (" + iata + ")");
            for (flight f : vols) {
                System.out.println(f);
            }

            ArrayList<flight> volsAffiches = vols;
            Platform.runLater(() -> earth.displayYellowBall(volsAffiches));
        }
        catch (Exception e) {
            System.out.println("Impossible de recuperer les vols vers " + iata + " : " + e.getMessage());
        }
    }
}