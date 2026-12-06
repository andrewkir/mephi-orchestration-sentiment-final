package ru.mephi.sentiment;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SentimentController {
    private final SentimentModel model = new SentimentModel();
    private final String pod = System.getenv().getOrDefault("HOSTNAME", "local");

    @GetMapping("/api/sentiment")
    ResponseEntity<Map<String, String>> classify(@RequestParam MultiValueMap<String, String> parameters) {
        List<String> texts = parameters.getOrDefault("text", List.of());
        if (texts.size() != 1 || texts.getFirst().isBlank() || texts.getFirst().length() > 2000) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "provide one text parameter, 1 to 2000 characters"));
        }

        return ResponseEntity.ok()
            .header("X-Served-By", pod)
            .body(Map.of("sentiment", model.predict(texts.getFirst())));
    }
}
