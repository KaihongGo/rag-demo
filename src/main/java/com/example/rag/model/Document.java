package com.example.rag.model;

import lombok.Data;
import java.util.List;

@Data
public class Document {
    private String id;
    private String content;
    private List<Double> vector;
}
