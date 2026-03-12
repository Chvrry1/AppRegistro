package com.backus.registro.infrastructure.dto;

public record ConfirmRequest(
        String signature,
        boolean reviewed // El flag que pediste
) {}
