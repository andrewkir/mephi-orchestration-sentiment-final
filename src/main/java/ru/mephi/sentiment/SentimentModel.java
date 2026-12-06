package ru.mephi.sentiment;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class SentimentModel {
    private final Map<String, Integer> positive = new HashMap<>();
    private final Map<String, Integer> negative = new HashMap<>();
    private final Set<String> vocabulary = new HashSet<>();
    private final int positiveTokens;
    private final int negativeTokens;

    SentimentModel() {
        positiveTokens = train(positive, new String[] {
            "hello great service", "love this excellent product", "amazing quality very happy",
            "wonderful experience highly recommended", "отличный сервис всё понравилось",
            "очень доволен хорошая работа", "прекрасный результат спасибо"
        });
        negativeTokens = train(negative, new String[] {
            "terrible service and bad quality", "hate this awful product", "very unhappy and disappointed",
            "horrible experience avoid", "ужасный сервис всё плохо",
            "очень недоволен плохая работа", "отвратительный результат разочарован"
        });
    }

    String predict(String text) {
        double score = 0;
        for (String token : tokenize(text)) {
            if (vocabulary.contains(token)) {
                double positiveProbability = (positive.getOrDefault(token, 0) + 1.0)
                    / (positiveTokens + vocabulary.size());
                double negativeProbability = (negative.getOrDefault(token, 0) + 1.0)
                    / (negativeTokens + vocabulary.size());
                score += Math.log(positiveProbability / negativeProbability);
            }
        }
        if (Math.abs(score) < 0.15) {
            return "neutral";
        }
        return score > 0 ? "positive" : "negative";
    }

    private int train(Map<String, Integer> counts, String[] examples) {
        int total = 0;
        for (String example : examples) {
            for (String token : tokenize(example)) {
                counts.merge(token, 1, Integer::sum);
                vocabulary.add(token);
                total++;
            }
        }
        return total;
    }

    private static String[] tokenize(String text) {
        return text.toLowerCase().split("[^\\p{L}]+");
    }
}
