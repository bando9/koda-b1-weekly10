package com.koda.kodadesk.category.models;

import java.time.LocalDateTime;

public record Category(
        long id,
        String name,
        String description,
        LocalDateTime CreatedAt) {

}
