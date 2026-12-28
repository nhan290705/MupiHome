package com.homestay.entity;

import com.homestay.enums.TranslationEntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import java.time.OffsetDateTime;
import jakarta.persistence.CheckConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "translations", uniqueConstraints = @UniqueConstraint(
        name = "uk_translation_field",
        columnNames = {"entity_type", "entity_id", "language_code", "field_name"}),
        check = @CheckConstraint(name = "ck_translation_field", constraint = "btrim(translated_value) <> '' and btrim(language_code) <> '' and ("
        + "(entity_type = 'BRANCH' and field_name in ('name', 'region'))"
        + " or (entity_type = 'PROPERTY' and field_name in ('name', 'address', 'description'))"
        + " or (entity_type = 'ROOM' and field_name in ('name', 'description'))"
        + " or (entity_type = 'AMENITY' and field_name in ('name'))"
        + " or (entity_type = 'BANNER' and field_name in ('title'))"
        + " or (entity_type = 'PAGE' and field_name in ('title', 'content', 'slug'))"
        + " or (entity_type = 'SURCHARGE' and field_name in ('name', 'description'))"
        + " or (entity_type = 'ROOM_PRICE' and field_name in ('name')))"))
public class Translation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, columnDefinition = "text")
    private TranslationEntityType entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @NotBlank
    @Column(name = "language_code", nullable = false, columnDefinition = "text")
    private String languageCode;

    @NotBlank
    @Column(name = "field_name", nullable = false, columnDefinition = "text")
    private String fieldName;

    @NotBlank
    @Column(name = "translated_value", nullable = false, columnDefinition = "text")
    private String translatedValue;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public TranslationEntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(TranslationEntityType entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getTranslatedValue() {
        return translatedValue;
    }

    public void setTranslatedValue(String translatedValue) {
        this.translatedValue = translatedValue;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
