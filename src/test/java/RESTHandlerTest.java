import com.aayushatharva.brotli4j.common.annotations.Local;
import org.bson.json.JsonObject;
import org.json.HTTP;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RESTHandlerTest {

    @Test
    void returnsSpeeches400ForInvalidPeriod() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?period=abc"))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());

    }
    @Test
    void returnsSpeakerForId() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers/11005212"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONObject jsonObject = new JSONObject(response.body());
        assertEquals("11005212", jsonObject.getString("id"));
        assertEquals("Marlene", jsonObject.getString("firstname"));
        assertEquals(20, jsonObject.getJSONArray("periods").get(0));
    }


    @Test
    void returnsSpeechesForId() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches/ID212801400"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONObject jsonObject = new JSONObject(response.body());
        assertEquals("11005212", jsonObject.getString("speaker"));
        assertEquals(21, jsonObject.getInt("wp"));
        assertEquals("ID212801400", jsonObject.getString("id"));

    }

    @Test
    void returnsNotFoundForInvalidParty() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers?party=abc"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, response.statusCode());
        assertEquals("404 not found", response.body());

    }

    @Test
    void returnsAllSpeechesForSpeaker() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?speakerId=11005212"))
                .timeout(Duration.ofSeconds(40))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i< jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals("11005212", jsonObject.getString("speaker"));
        }

    }

    @Test
    void returns400ForInvalidDateTimeline() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?from=abc&to=2025-05-31"))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());

    }

    @Test
    void returnsSpeechesForDateTimeline() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?from=2026-01-01&to=2026-01-14"))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                    "EEE MMM dd HH:mm:ss z uuuu", Locale.ENGLISH  // I inspired from searching by ai tools because it was a bit difficult to convert it.
            );

            String dateText = jsonObject.getString("date");
            LocalDate speechDate = ZonedDateTime.parse(dateText, formatter).toLocalDate();
            LocalDate fromCheck = LocalDate.parse("2026-01-01");
            LocalDate toCheck = LocalDate.parse("2026-01-14");
            assertTrue(!speechDate.isBefore(fromCheck));
            assertTrue(!speechDate.isAfter(toCheck));
        }
    }


    @Test
    void returnsSpeakerWithIdAndPeriod() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?speakerId=11005212&period=21"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals("Marlene Schönberger", jsonObject.getString("speaker_name"));
            assertEquals("11005212", jsonObject.getString("speaker"));
            assertEquals(21, jsonObject.getInt("wp"));
        }

    }

    @Test
    void returns404ForInvalidId() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers/1120504"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, response.statusCode());

    }

    @Test
    void returnsSpeakerForParty() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers?party=DIE%20LINKE."))
                .timeout(Duration.ofSeconds(25))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals("DIE LINKE.", jsonObject.getString("party"));
        }


    }

    @Test
    void returnsSpeakerForPeriod() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers?period=16"))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            JSONArray periods = jsonObject.getJSONArray("periods");
            assertTrue(periods.toList().contains(16));
        }
    }

    @Test
    void returnsSpeakerForPartyAndPeriod() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers?party=CDU&period=16"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals("CDU", jsonObject.getString("party"));
            JSONArray periods = jsonObject.getJSONArray("periods");
            assertTrue(periods.toList().contains(16));
        }
    }

    @Test
    void returnsSpeakers400ForInvalidPeriod() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers?period=abc"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());
    }

    @Test
    void returnsSpeechesForPeriod() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?period=21"))
                .timeout(Duration.ofSeconds(40))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals(21, jsonObject.getInt("wp"));
        }
    }

    @Test
    void returnsSpeeches404ForInvalidSpeakerId() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?speakerId=ID100000"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, response.statusCode());
    }

    @Test
    void returnsSpeechesForSpeakerPeriodDate() throws  Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches?speakerId=11005212&period=21&from=2025-01-01&to=2025-12-31"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JSONArray jsonArray = new JSONArray(response.body());
        for (int i = 0; i < jsonArray.length(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            assertEquals("11005212", jsonObject.getString("speaker"));
            assertEquals(21, jsonObject.getInt("wp"));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                    "EEE MMM dd HH:mm:ss z uuuu", Locale.ENGLISH  // I inspired from searching by ai tools because it was a bit difficult to convert it.
            );

            String dateText = jsonObject.getString("date");
            LocalDate speechDate = ZonedDateTime.parse(dateText, formatter).toLocalDate();
            LocalDate fromCheck = LocalDate.parse("2025-01-01");
            LocalDate toCheck = LocalDate.parse("2025-12-31");
            assertTrue(!speechDate.isBefore(fromCheck));
            assertTrue(!speechDate.isAfter(toCheck));

        }
    }
    @Test
    void returnsAllSpeakers() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speakers"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }
    @Test
    void returnAllSpeeches() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }
}
