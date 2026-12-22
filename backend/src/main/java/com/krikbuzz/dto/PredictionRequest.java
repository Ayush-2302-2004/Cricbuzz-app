package com.krikbuzz.dto;
import jakarta.validation.constraints.*;
public record PredictionRequest(@NotNull @Min(1) @Max(2) Integer innings,@NotNull @Min(1) @Max(20) Integer over,@NotNull @Pattern(regexp="0-5|6-10|11\\+") String bucket){}
