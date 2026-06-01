package org.eventify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record EventRegistrationDTO(
    @NotBlank(message = "El nombre del evento es obligatorio")
    String eventName,

    @NotNull(message = "La fecha del evento es obligatoria")
    LocalDate eventDate,

    @NotNull(message = "Debe seleccionar un lugar (Site)")
    Long siteId,

    @NotNull(message = "Debe seleccionar al menos una categoría")
    List<Long> categoryIds
) {}
