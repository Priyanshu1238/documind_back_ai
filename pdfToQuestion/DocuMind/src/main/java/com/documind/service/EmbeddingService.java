package com.documind.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class EmbeddingService {

    public List<Double> getEmbedding(String text) {
        RestTemplate restTemplate = new RestTemplate();

        String url = "http://localhost:5001/embed";

        Map<String, String> request = new HashMap<>();
        request.put("text", text);

        List<Double> response = restTemplate.postForObject(url, request, List.class);

        return response;
    }
}