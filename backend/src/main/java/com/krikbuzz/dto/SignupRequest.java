package com.krikbuzz.dto;
import jakarta.validation.constraints.*;
public record SignupRequest(@Email @NotBlank String email,@Size(min=8,max=72) @NotNull String password,@NotBlank String name){}
