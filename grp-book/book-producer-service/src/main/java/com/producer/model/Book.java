package com.producer.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "BOOKS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @Column(name = "BOOK_ID")
    @SequenceGenerator(name = "book_seq", sequenceName = "BOOK_SEQ", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "book_seq")
    private Long id;

    @Column(name = "TITLE", nullable = false)
    private String title;

    @Column(name = "AUTHOR")
    private String author;

    @Column(name = "ISBN", length = 20, unique = true)
    private String isbn;

    @Column(name = "DESCRIPTION", columnDefinition = "CLOB")
    private String description;

    @Column(name = "PRICE", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "PUBLISHED_DATE")
    private LocalDate publishedDate;

    @Column(name = "ACTIVE", length = 1)
    @Convert(converter = BooleanYNConverter.class)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    // New isFavourite column mapped like ACTIVE
    @Column(name = "IS_FAVOURITE", length = 1)
    @Convert(converter = BooleanYNConverter.class)
    @Builder.Default
    private Boolean isFavourite = false;

    @Column(name = "IMAGE_URL")
    private String imageUrl;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (active == null) active = true;
        if (isFavourite == null) isFavourite = false;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Converter for CHAR(1) 'Y'/'N' to Boolean
    @Converter
    public static class BooleanYNConverter implements AttributeConverter<Boolean, String> {

        @Override
        public String convertToDatabaseColumn(Boolean attribute) {
            if (attribute == null) return null;
            return attribute ? "Y" : "N";
        }

        @Override
        public Boolean convertToEntityAttribute(String dbData) {
            if (dbData == null) return null;
            return "Y".equalsIgnoreCase(dbData);
        }
    }
}
