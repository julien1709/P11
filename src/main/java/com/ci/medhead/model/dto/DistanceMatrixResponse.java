package com.ci.medhead.model.dto;

import java.util.List;

public record DistanceMatrixResponse(List<Row> rows) {
    public record Row(List<Element> elements) {}
    public record Element(Distance distance, String status) {}
    public record Distance(String text, int value) {} // value = mètres
}
