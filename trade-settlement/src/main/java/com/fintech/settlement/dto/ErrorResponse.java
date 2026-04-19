package com.fintech.settlement.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @AllArgsConstructor @NoArgsConstructor @Builder
public class ErrorResponse {
    public String error;
    public String message;
    public LocalDateTime timestamp;
}

