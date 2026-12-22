package com.krikbuzz.dto;
import jakarta.validation.constraints.*;
public record AskRequest(@NotBlank @Size(max=300) String question){}
