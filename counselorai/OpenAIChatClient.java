package counselorai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Optional OpenAI client (no external JSON dependency).
 *
 * If parsing fails, this will return the raw response body.
 */
public final class OpenAIChatClient implements LLMClient {
    private final HttpClient http;
    private final String apiKey;
    private final String model;

    public OpenAIChatClient(String apiKey, String model) {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        this.apiKey = apiKey;
        this.model = (model == null || model.isBlank()) ? "gpt-4o-mini" : model.trim();
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        String payload = buildPayload(systemPrompt, userPrompt);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String body = resp.body();
            // Typical shape: choices[0].message.content
            String content = JsonUtil.extractFirstJsonStringValue(body, "content");
            if (content != null && !content.isBlank()) {
                return content.trim();
            }
            return body == null ? "" : body.trim();
        } catch (Exception e) {
            throw new RuntimeException("OpenAI request failed: " + e.getMessage(), e);
        }
    }

    private String buildPayload(String systemPrompt, String userPrompt) {
        String sys = Strings.nullToEmpty(systemPrompt).trim();
        String usr = Strings.nullToEmpty(userPrompt).trim();

        // Minimal JSON (strings only)
        // {
        //   "model": "...",
        //   "messages": [
        //     {"role":"system","content":"..."},
        //     {"role":"user","content":"..."}
        //   ],
        //   "temperature": 0.3
        // }
        Map<String, String> sysMsg = new LinkedHashMap<>();
        sysMsg.put("role", "system");
        sysMsg.put("content", sys);
        Map<String, String> usrMsg = new LinkedHashMap<>();
        usrMsg.put("role", "user");
        usrMsg.put("content", usr);

        return "{"
                + "\"model\":\"" + JsonUtil.jsonEscape(model) + "\","
                + "\"messages\":["
                + JsonUtil.obj(sysMsg) + ","
                + JsonUtil.obj(usrMsg)
                + "],"
                + "\"temperature\":0.3"
                + "}";
    }
}

