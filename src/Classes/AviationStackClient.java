package Classes;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AviationStackClient {

    private static final String BASE_URL = "https://api.aviationstack.com/v1/flights";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String accessKey;

    public AviationStackClient(String accessKey) {
        if (accessKey == null || accessKey.isBlank()) {
            throw new IllegalArgumentException("token manquant");
        }
        this.accessKey = accessKey;
    }

    public String getDepartures(String iata) throws IOException, InterruptedException {
        String url = BASE_URL
                + "?access_key=" + accessKey
                + "&dep_iata=" + iata
                + "&limit=100";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Erreur HTTP " + response.statusCode() + response.body());
        }
        return response.body();
    }
}