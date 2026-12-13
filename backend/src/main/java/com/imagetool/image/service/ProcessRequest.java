package com.imagetool.image.service;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

/**
 * @param operation    operation name, see GET /api/operations
 * @param params       numeric parameters; missing ones use defaults, out-of-range ones are clamped
 * @param maskImageId  optional: apply only where this (same-size) mask image is dark
 * @param splitPercent optional: show the result only on the left part of the image
 */
public record ProcessRequest(
        @NotBlank String operation,
        Map<String, Double> params,
        String maskImageId,
        @DecimalMin("0") @DecimalMax("100") Double splitPercent) {}
