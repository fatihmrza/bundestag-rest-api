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

/**
 * Tests the REST routes through HTTP requests.
 * The application must be running on port 7070.
 * @author Fatih Mirza
 */
public class RESTHandlerTest {

    /**
     * Checks that an invalid speech period returns status 400.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks the information returned for a known speaker ID.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks the information returned for a known speech ID.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks that an unknown party returns status 404.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the returned speeches belong to the requested speaker.
     * @throws Exception if the request or response processing fails
     */
    @Test
    void returnsAllSpeechesForSpeakerId () throws Exception{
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

    /**
     * Checks that an invalid date format returns status 400.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the returned speech dates are within the requested range.
     * @throws Exception if the request or date processing fails
     */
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


    /**
     * Checks that the speeches match both the speaker ID and period.
     * @throws Exception if the request or response processing fails
     */
    @Test
    void returnsSpeechesWithIdAndPeriod() throws Exception {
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

    /**
     * Checks that an unknown speaker ID returns status 404.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the speakers belong to the requested party.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks that the speakers have the requested legislative period.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks that the speakers match both the party and period.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks that an invalid speaker period returns status 400.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the speeches have the requested legislative period.
     * @throws Exception if the request or response processing fails
     */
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

    /**
     * Checks that an unknown speaker ID returns status 404 for speeches.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the speeches match the speaker, period and date range.
     * @throws Exception if the request or date processing fails
     */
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

    /**
     * Checks that the speaker route returns status 200 without filters.
     * @throws Exception if the request fails
     */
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

    /**
     * Checks that the speech route returns status 200 without filters.
     * @throws Exception if the request fails
     */
    @Test
    void returnsAllSpeeches() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:7070/speeches"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }
}
