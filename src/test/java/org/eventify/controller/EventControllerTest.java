package org.eventify.controller;

import org.eventify.Service.EventService;
import org.eventify.models.Event;
import org.eventify.models.Site;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
public class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Test
    void testGetAllEvents() throws Exception {
        // Arrange — usar el constructor correcto (id, name, date, site, categories)
        Site site = new Site(1L, "Sala Principal", "Calle 1", "Bogotá", 100);
        Event event1 = new Event(1L, "Concert Hall", LocalDate.now(), site, List.of());
        Event event2 = new Event(2L, "Stadium",      LocalDate.now(), site, List.of());

        when(eventService.getAll(any(Pageable.class)))
                .thenReturn(new SliceImpl<>(Arrays.asList(event1, event2)));

        // Act & Assert
        mockMvc.perform(get("/event/")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Concert Hall"));
    }

    @Test
    void testGetEventById() throws Exception {
        // Arrange
        Site site = new Site(1L, "Sala Principal", "Calle 1", "Bogotá", 100);
        Event event = new Event(1L, "Concert Hall", LocalDate.now(), site, List.of());

        when(eventService.getByID(1L)).thenReturn(event);

        // Act & Assert
        mockMvc.perform(get("/event/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Concert Hall"));
    }
}
