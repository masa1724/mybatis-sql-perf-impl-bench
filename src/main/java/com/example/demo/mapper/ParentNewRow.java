package com.example.demo.mapper;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ParentNewRow {
    private String manageId;
    private String baseId;
    private String bk1;
    private String bk2;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}