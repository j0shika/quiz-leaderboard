import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class QuizLeaderboard {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final String REG_NO = "RA2311030020024";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final HttpClient client = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        for (int poll = 0; poll <= 9; poll++) {
            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = mapper.readTree(response.body());
            JsonNode events = root.path("events");

            for (JsonNode event : events) {
                String roundId = event.path("roundId").asText();
                String participant = event.path("participant").asText();
                int score = event.path("score").asInt();
                String key = roundId + "|" + participant;

                if (seen.add(key)) {
                    scores.merge(participant, score, Integer::sum);
                }
            }

            System.out.println("Poll " + poll + " done.");

            if (poll < 9) {
                Thread.sleep(5000);
            }
        }

        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        ArrayNode leaderboardArray = mapper.createArrayNode();
        for (Map.Entry<String, Integer> entry : leaderboard) {
            ObjectNode node = mapper.createObjectNode();
            node.put("participant", entry.getKey());
            node.put("totalScore", entry.getValue());
            leaderboardArray.add(node);
        }

        ObjectNode payload = mapper.createObjectNode();
        payload.put("regNo", REG_NO);
        payload.set("leaderboard", leaderboardArray);

        HttpRequest submitRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
                .build();

        HttpResponse<String> submitResponse = client.send(submitRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("\nSubmission Response:");
        System.out.println(submitResponse.body());
    }
}
