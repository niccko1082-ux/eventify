package org.eventify.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.eventify.Service.EventService;
import org.eventify.dto.EventRegistrationDTO;
import org.eventify.models.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import io.swagger.v3.oas.annotations.Parameter;
import java.time.LocalDate;
import org.eventify.dto.EventSummaryDTO;

@Tag(name = "Event", description = "Endpoints para la gestión de eventos (Events)")
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    public final EventService eventService;

    @Operation(summary = "Obtener un evento por ID", description = "Devuelve los detalles de un evento basándose en su ID.", responses = {
            @ApiResponse(responseCode = "200", description = "Evento encontrado"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado", content = @Content)
    })

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Event getById(@PathVariable Long id){
        return eventService.getByID(id);
    }
    
    @Operation(summary = "Obtener todos los eventos filtrados", 
               description = "Devuelve una lista paginada (Slice) con resúmenes de eventos (EventSummaryDTO). Los eventos borrados lógicamente (is_active = false) no son devueltos. Permite filtrado relacional avanzado.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Slice<EventSummaryDTO> getAll(
            @Parameter(description = "Filtro por ciudad exacta del recinto") @RequestParam(required = false) String city,
            @Parameter(description = "ID de la categoría relacionada") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Capacidad mínima del recinto") @RequestParam(required = false) Integer minCapacity,
            @Parameter(description = "Fecha de inicio del rango (YYYY-MM-DD)") @RequestParam(required = false) LocalDate startDate,
            @Parameter(description = "Fecha de fin del rango (YYYY-MM-DD)") @RequestParam(required = false) LocalDate endDate,
            @Parameter(description = "Configuración de paginación") @PageableDefault(page = 0, size = 10) Pageable pageable){
        return eventService.getFilteredEvents(city, categoryId, minCapacity, startDate, endDate, pageable);
    }

    @Operation(summary = "Crear un nuevo evento", description = "Registra un nuevo evento en el sistema.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @RequestBody EventRegistrationDTO dto){
        return eventService.create(dto);
    }

    @Operation(summary = "Eliminar un evento", description = "Elimina un evento existente utilizando su ID.", responses = {
            @ApiResponse(responseCode = "200", description = "Evento eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public boolean delete(@PathVariable Long id){
        return eventService.delete(id);
    }

    @Operation(summary = "Actualizar un evento", description = "Modifica los datos de un evento existente.", responses = {
            @ApiResponse(responseCode = "200", description = "Evento actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado", content = @Content)
    })
    @PutMapping("{id}")
    @ResponseStatus(HttpStatus.OK)
    public Event update(@PathVariable Long id, @RequestBody Event event){
        return eventService.update(id, event);
    }
}
