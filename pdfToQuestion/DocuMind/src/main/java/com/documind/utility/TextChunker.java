package com.documind.utility;

import java.util.*;

public class TextChunker {

    public static List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();

        int chunkSize = 500;
        int overlap = 100;

        for (int i = 0; i < text.length(); i += (chunkSize - overlap)) {
            int end = Math.min(i + chunkSize, text.length());
            chunks.add(text.substring(i, end));
        }

        return chunks;
    }
}