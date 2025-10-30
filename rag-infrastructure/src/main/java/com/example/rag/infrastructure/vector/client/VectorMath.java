package com.example.rag.infrastructure.vector.client;

import java.util.List;

final class VectorMath {

    private VectorMath() {
    }

    static double cosineSimilarity(List<Float> left, List<Float> right) {
        if (left.size() != right.size()) {
            throw new IllegalArgumentException("Vector dimension mismatch");
        }

        double dot = 0.0;
        double leftNorm = 0.0;
        double rightNorm = 0.0;
        for (int i = 0; i < left.size(); i++) {
            double l = left.get(i);
            double r = right.get(i);
            dot += l * r;
            leftNorm += l * l;
            rightNorm += r * r;
        }

        if (leftNorm == 0 || rightNorm == 0) {
            return 0.0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }
}

