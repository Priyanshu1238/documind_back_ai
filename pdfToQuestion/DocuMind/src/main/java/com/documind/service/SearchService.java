package com.documind.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.documind.model.ChunckData;



@Service
public class SearchService {

    private final List<ChunckData> database = new ArrayList<>();
    
    
    
    public List<String> getAllChunks() {

        List<String> allChunks = new ArrayList<>();

        for (ChunckData data : database) {
            allChunks.add(data.getText());  // or getChunk() depending on your model
        }

        return allChunks;
    }
    
    public void clearAll() {
        database.clear();  // or whatever list you are using
    }

    public void saveChunk(ChunckData chunk) {
        database.add(chunk);
    }

    public double cosineSimilarity(List<Double> a, List<Double> b) {
        double dot = 0, normA = 0, normB = 0;

        for (int i = 0; i < a.size(); i++) {
            dot += a.get(i) * b.get(i);
            normA += Math.pow(a.get(i), 2);
            normB += Math.pow(b.get(i), 2);
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public List<String> getTopChunks(List<Double> queryEmbedding) {
        return database.stream()
                .sorted((a, b) -> Double.compare(
                        cosineSimilarity(b.getEmbedding(), queryEmbedding),
                        cosineSimilarity(a.getEmbedding(), queryEmbedding)))
                .limit(3)
                .map(ChunckData::getText)
                .toList();
    }
}