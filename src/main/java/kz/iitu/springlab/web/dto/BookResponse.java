package kz.iitu.springlab.web.dto;

import kz.iitu.springlab.web.Genre;
import java.time.Instant;
import java.io.Serializable;

public record BookResponse(
        Long id,
        String title,
        String author,
        int year,
        Genre genre,
        Instant createdAt
) implements Serializable {
}
