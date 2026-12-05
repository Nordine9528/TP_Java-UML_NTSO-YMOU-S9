package Classes;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;

public class JsonFlightFiller {

    private ArrayList<flight> list = new ArrayList<flight>();

    public JsonFlightFiller(String jsonString, World w) {
        try {
            InputStream is = new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));
            JsonReader rdr = Json.createReader(is);
            JsonObject obj = rdr.readObject();
            JsonArray results = obj.getJsonArray("data");

            for (JsonObject result : results.getValuesAs(JsonObject.class)) {
                try {
                    JsonObject dep = result.getJsonObject("departure");
                    JsonObject arr = result.getJsonObject("arrival");
                    JsonObject airline = result.getJsonObject("airline");
                    JsonObject flight = result.getJsonObject("flight");

                    Aeroport departure = w.findByCode(dep.getString("iata"));
                    Aeroport arrival = w.findByCode(arr.getString("iata"));

                    // aéroport pas dans World (pas un large_airport) : on passe au vol suivant
                    if (departure == null || arrival == null) {
                        continue;
                    }

                    String airLineCode = airline.getString("iata");
                    String airLineName = airline.getString("name");
                    int number = Integer.parseInt(flight.getString("number"));
                    LocalDateTime departureTime = OffsetDateTime.parse(dep.getString("scheduled")).toLocalDateTime();
                    LocalDateTime arrivalTime = OffsetDateTime.parse(arr.getString("scheduled")).toLocalDateTime();

                    list.add(new flight(airLineCode, airLineName, number, departure, arrival, departureTime, arrivalTime));
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ArrayList<flight> getList() {
        return list;
    }

    public void displayFlight() {
        for (flight f : list) {
            System.out.println(f);
        }
    }

    public static void main(String[] args) {
        try {
            World w = new World("src/data/airport-codes_no_comma.csv");
            BufferedReader br = new BufferedReader(new FileReader("src/data/JsonOrly.txt"));
            String test = br.readLine();
            JsonFlightFiller jSonFlightFiller = new JsonFlightFiller(test, w);
            jSonFlightFiller.displayFlight();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}