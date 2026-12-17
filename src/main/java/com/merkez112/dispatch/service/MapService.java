package com.merkez112.dispatch.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.merkez112.dispatch.entity.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class MapService {

    private static final Logger log = LoggerFactory.getLogger(MapService.class);
    private static final String OSRM_URL =
            "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(java.net.http.HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // OSRM üzerinden gerçek yol rotası (animasyon için waypoint listesi)
    public List<double[]> getRouteWaypoints(Location origin, Location destination) {
        try {
            String url = String.format(Locale.US, OSRM_URL,
                    origin.getLongitude(),  origin.getLatitude(),
                    destination.getLongitude(), destination.getLatitude());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "dispatch-app/1.0")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("OSRM HTTP {}: {}", response.statusCode(), response.body().substring(0, Math.min(200, response.body().length())));
            } else {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode routesNode = root.path("routes");
                if (routesNode.isArray() && routesNode.size() > 0) {
                    JsonNode coords = routesNode.get(0).path("geometry").path("coordinates");
                    if (coords.isArray() && coords.size() >= 2) {
                        List<double[]> waypoints = new ArrayList<>();
                        for (JsonNode coord : coords) {
                            // OSRM [lng, lat] → Leaflet [lat, lng]
                            waypoints.add(new double[]{coord.get(1).asDouble(), coord.get(0).asDouble()});
                        }
                        log.info("OSRM rota alındı: {} waypoint", waypoints.size());
                        return waypoints;
                    }
                }
                log.warn("OSRM geçerli rota bulunamadı: {}", root.path("code").asText("?"));
            }
        } catch (Exception e) {
            log.warn("OSRM rota alınamadı, düz hat fallback: {} - {}", e.getClass().getSimpleName(), e.getMessage());
        }
        return straightLineWaypoints(origin, destination, 50);
    }

    private List<double[]> straightLineWaypoints(Location from, Location to, int steps) {
        List<double[]> points = new ArrayList<>();
        for (int i = 0; i <= steps; i++) {
            double ratio = (double) i / steps;
            points.add(new double[]{
                from.getLatitude()  + (to.getLatitude()  - from.getLatitude())  * ratio,
                from.getLongitude() + (to.getLongitude() - from.getLongitude()) * ratio
            });
        }
        return points;
    }
}
