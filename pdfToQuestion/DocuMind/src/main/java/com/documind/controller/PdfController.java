package com.documind.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.documind.model.ChunckData;
import com.documind.service.EmbeddingService;
import com.documind.service.GroqService;
import com.documind.service.PdfService;
import com.documind.service.SearchService;
import com.documind.utility.TextChunker;



@CrossOrigin("https://d0cum1nd.netlify.app/")
@RestController
@RequestMapping("/api")
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private SearchService searchService;

    @Autowired
    private GroqService groqService;

    @PostMapping("/upload")
    public String upload(@RequestParam MultipartFile file) {
    	
    	searchService.clearAll();

        String text = pdfService.extractText(file);

        List<String> chunks = TextChunker.chunkText(text);

        for (String chunk : chunks) {
            List<Double> embedding = embeddingService.getEmbedding(chunk);
            searchService.saveChunk(new ChunckData(chunk, embedding));
        }

        return "PDF processed successfully!";
    }

    @PostMapping("/ask")
    public String ask(@RequestBody String question) {

        List<Double> queryEmbedding = embeddingService.getEmbedding(question);

        List<String> topChunks = searchService.getTopChunks(queryEmbedding);

        String context = String.join("\n", topChunks);

        return groqService.askLLM(context, question);
    }
    
    @PostMapping("/generate-questions")
    public List<String> generateQuestions(@RequestParam int count) {

        // Step 1: Create a generic query
        String query = "Generate important questions from this document";

        // Step 2: Get embedding of query
        List<Double> queryEmbedding = embeddingService.getEmbedding(query);

        // Step 3: Fetch relevant chunks
        List<String> topChunks = searchService.getTopChunks(queryEmbedding);
        
        if (topChunks == null || topChunks.isEmpty()) {
            return null;
        }

        // Step 4: Create context
        String context = String.join("\n", topChunks);

        // Step 5: Call LLM
        return groqService.generateQuestions(context, count);
    }
    
    @PostMapping("/generate-mcq")
    public List<Map<String, Object>> generateMCQ(@RequestParam int count) {

        // ❗ get context same as ask()
        List<String> allChunks = searchService.getAllChunks();

        if (allChunks.isEmpty()) {
            return null; // frontend will handle
        }

        String context = String.join("\n", allChunks);

        return groqService.generateMCQ(context, count);
    }
}