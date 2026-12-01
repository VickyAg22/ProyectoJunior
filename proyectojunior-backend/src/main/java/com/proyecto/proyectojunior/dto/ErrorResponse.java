package com.proyecto.proyectojunior.dto;

import java.util.Map;

public record ErrorResponse(String mensaje, Map<String, String> detalles) {}