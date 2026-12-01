package com.producer.dto;

import java.math.BigDecimal;

public record CreateBookRequest(
        String title,
        String description,
        String author,
        BigDecimal price,
        String imageUrl
) {
}


