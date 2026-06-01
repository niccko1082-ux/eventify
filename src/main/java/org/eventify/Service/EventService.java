package org.eventify.Service;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.eventify.Repository.EventRepository;
import org.eventify.Repository.SiteRepository;
import org.eventify.Repository.CategoryRepository;
import org.eventify.dto.EventRegistrationDTO;
import org.eventify.dto.EventSummaryDTO;
import org.eventify.models.Category;
import org.eventify.models.Event;
import org.eventify.models.Site;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final SiteRepository siteRepository;
    private final CategoryRepository categoryRepository;

    public Slice<Event> getAll(Pageable pageable){
        return eventRepository.findAll(pageable);
    }

    public Slice<EventSummaryDTO> getFilteredEvents(String city, Long categoryId, Integer minCapacity, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return eventRepository.findFilteredEvents(city, categoryId, minCapacity, startDate, endDate, pageable);
    }

    public Event getByID(Long id){
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado con ID: " + id));
    }

    public Event create(EventRegistrationDTO dto){
        Site site = siteRepository.findById(dto.siteId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar (Site) no encontrado"));

        List<Category> categories = categoryRepository.findAllById(dto.categoryIds());
        if (categories.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe proporcionar categorías válidas");
        }

        Event event = new Event();
        event.setName(dto.eventName());
        event.setDate(dto.eventDate());
        event.setSite(site);
        event.setCategories(categories);

        return eventRepository.save(event);
    }

    public boolean delete (Long id){
        if(id == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID de entrada debe ser válido");
        }
        if(!eventRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado con ID: " + id);
        }
        eventRepository.deleteById(id);
        return true;
    }

    public Event update(Long id, Event event){
        if(id == null || event == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete todos los parámetros");
        }
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado con ID: " + id));
        
        existingEvent.setName(event.getName());

        
        return eventRepository.save(existingEvent);
    }
}
