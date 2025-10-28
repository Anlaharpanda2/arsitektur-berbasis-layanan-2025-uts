package com.anla.uts.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JsonDataDto {
    private Long id;
    private String fileName;
    private LocalDateTime createdAt;

    public JsonDataDto(Long id, String fileName, LocalDateTime createdAt) {
        this.id = id;
        this.fileName = fileName;
        this.createdAt = createdAt;
    }
}
