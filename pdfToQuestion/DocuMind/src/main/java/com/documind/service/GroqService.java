package com.documind.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String API_KEY;

    @Value("${groq.model}")
    private String MODEL;
    
    
    
    
    
    
    
    
    
    public List<String> generateQuestions(String context, int numQuestions) {

        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.groq.com/openai/v1/chat/completions";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", MODEL);

            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content",
                            "You are a teacher. Generate clear, simple questions from the given context."),
                    Map.of("role", "user", "content",
                            "Context:\n" + context +
                            "\n\nGenerate " + numQuestions + " questions. Return ONLY questions as numbered list.")
            );

            requestBody.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + API_KEY);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, request, Map.class);

            // Extract response
            Map<String, Object> responseBody = response.getBody();

            List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) responseBody.get("choices");

            Map<String, Object> message =
                    (Map<String, Object>) choices.get(0).get("message");

            String content = message.get("content").toString();

            // ✅ Convert numbered text → List<String>
            return Arrays.stream(content.split("\n"))
                    .filter(line -> line.matches("^\\d+\\..*"))
                    .map(line -> line.replaceAll("^\\d+\\.\\s*", ""))
                    .toList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of("Error generating questions");
        }
    }
    
    
    
    
    
    
    

    public String askLLM(String context, String question) {

        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.groq.com/openai/v1/chat/completions";

            // Request Body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", MODEL);

            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content",
                            "Answer in simple, short, easy language. Use only given context."),
                    Map.of("role", "user", "content",
                            "Context:\n" + context + "\n\nQuestion:\n" + question)
            );

            requestBody.put("messages", messages);

            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + API_KEY);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            // API Call
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, request, Map.class);

            // ✅ SAFE PARSING
            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null) {
                return "No response from AI";
            }

            List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) responseBody.get("choices");

            if (choices == null || choices.isEmpty()) {
                return "No answer generated";
            }

            Map<String, Object> firstChoice = choices.get(0);
            Map<String, Object> message =
                    (Map<String, Object>) firstChoice.get("message");

            return message.get("content").toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Unable to process request";
        }
    }
    
    
    
    
    public List<Map<String, Object>> generateMCQ(String context, int count) {

        RestTemplate restTemplate = new RestTemplate();
        String url = "https://api.groq.com/openai/v1/chat/completions";

        String prompt = "Generate " + count + " multiple choice questions from the context.\n"
                + "Each question should have 4 options and one correct answer.\n"
                + "Return JSON format like:\n"
                + "[{question:'', options:['','','',''], correctAnswer:''}]";

        Map<String, Object> body = new HashMap<>();
        body.put("model", "llama-3.3-70b-versatile");

        List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", "You are a quiz generator"),
                Map.of("role", "user", "content", "Context:\n" + context + "\n" + prompt)
        );

        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + API_KEY);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        Map<String, Object> responseBody = response.getBody();

        List<Map<String, Object>> choices =
                (List<Map<String, Object>>) responseBody.get("choices");

        Map<String, Object> message =
                (Map<String, Object>) choices.get(0).get("message");

        String content = message.get("content").toString();

        // ⚠️ IMPORTANT: Convert string JSON → Java object
        try {
        	try {
        	    // 🔥 Extract only JSON part
        	    int start = content.indexOf("[");
        	    int end = content.lastIndexOf("]") + 1;

        	    if (start == -1 || end == -1) {
        	        return List.of(); // invalid response
        	    }

        	    String jsonOnly = content.substring(start, end);

        	    ObjectMapper mapper = new ObjectMapper();
        	    return mapper.readValue(jsonOnly, List.class);

        	} catch (Exception e) {
        	    e.printStackTrace();
        	    return List.of();
        	}
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}