package com.krikbuzz.dto;
import jakarta.validation.constraints.*;
public record ChatRequest(@NotBlank @Size(max=300) String text){}
