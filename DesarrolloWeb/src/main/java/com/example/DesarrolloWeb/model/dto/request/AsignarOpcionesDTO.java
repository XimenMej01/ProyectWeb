package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.List;
public record AsignarOpcionesDTO(@NotNull List<Long> idsOpcion) {}
