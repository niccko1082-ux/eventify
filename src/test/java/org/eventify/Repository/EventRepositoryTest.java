package org.eventify.Repository;

import org.eventify.models.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class EventRepositoryTest {

    @Autowired
    private EventRepository eventRepository;

    @Test
    public void testSaveAndFindByNameContainingIgnoreCase() {
        // Arrange — usar builder con setters (NoArgsConstructor + Lombok)
        Event event1 = new Event();
        event1.setName("Concierto de Rock");

        Event event2 = new Event();
        event2.setName("Concierto Sinfónico");

        eventRepository.save(event1);
        eventRepository.save(event2);

        // Act — findByNameContainingIgnoreCase retorna Slice, no Page
        PageRequest pageable = PageRequest.of(0, 10);
        Slice<Event> result = eventRepository.findByNameContainingIgnoreCase("concierto", pageable);

        // Assert
        assertEquals(2, result.getNumberOfElements());
        assertTrue(result.getContent().stream().anyMatch(e -> e.getName().equals("Concierto de Rock")));
    }
}
