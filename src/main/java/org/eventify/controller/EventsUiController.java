package org.eventify.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.eventify.Repository.CategoryRepository;
import org.eventify.Repository.SiteRepository;
import org.eventify.Service.EventService;
import org.eventify.dto.EventRegistrationDTO;
import org.eventify.dto.EventSummaryDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.ArrayList;

@Hidden
@Controller
@RequestMapping("/admin")
public class EventsUiController {

    private final EventService eventService;
    private final SiteRepository siteRepository;
    private final CategoryRepository categoryRepository;

    public EventsUiController(EventService eventService, SiteRepository siteRepository, CategoryRepository categoryRepository) {
        this.eventService = eventService;
        this.siteRepository = siteRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/events/new")
    public String showRegistrationForm(Model model){
        model.addAttribute("registrationDTO", new EventRegistrationDTO("", LocalDate.now(), null, new ArrayList<>()));
        model.addAttribute("sites", siteRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        return "event-form";
    }

    @PostMapping("/events")
    public String registerEventsAndSite(@ModelAttribute("registrationDTO") EventRegistrationDTO dto){
        eventService.create(dto);
        return "redirect:/admin/events/new?success";
    }

    @GetMapping("/events")
    public String listEvents(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        Slice<EventSummaryDTO> slice = eventService.getFilteredEvents(city, categoryId, minCapacity, startDate, endDate, PageRequest.of(page, size));
        
        model.addAttribute("events", slice.toList());
        model.addAttribute("hasPrevious", slice.hasPrevious());
        model.addAttribute("hasNext", slice.hasNext());
        model.addAttribute("currentPage", page);
        
        // Pass filters to UI
        model.addAttribute("city", city);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minCapacity", minCapacity);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        
        model.addAttribute("categories", categoryRepository.findAll());

        return "event-list";
    }
}
