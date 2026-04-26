package com.documind.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ChunckData {
    private String text;
    private List<Double> embedding;
}