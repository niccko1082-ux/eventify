package org.eventify.Repository;

import org.eventify.models.Event;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.eventify.dto.EventSummaryDTO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    @EntityGraph(attributePaths = {"site", "categories"})
    Optional<Event> findById(Long id);

    @Query("SELECT new org.eventify.dto.EventSummaryDTO(e.id, e.name, e.date, e.site.siteName, e.site.city) " +
           "FROM Event e " +
           "WHERE (:city IS NULL OR e.site.city = :city) " +
           "  AND (:categoryId IS NULL OR EXISTS(SELECT c FROM e.categories c WHERE c.id = :categoryId)) " +
           "  AND (:minCapacity IS NULL OR e.site.capacity >= :minCapacity) " +
           "  AND (:startDate IS NULL OR e.date >= :startDate) " +
           "  AND (:endDate IS NULL OR e.date <= :endDate) " +
           "ORDER BY e.date DESC")
    Slice<EventSummaryDTO> findFilteredEvents(
            @Param("city") String city, 
            @Param("categoryId") Long categoryId, 
            @Param("minCapacity") Integer minCapacity, 
            @Param("startDate") LocalDate startDate, 
            @Param("endDate") LocalDate endDate, 
            Pageable pageable);

    Slice<Event> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query(value = "select * from events where is_active = false ", nativeQuery = true)
    Slice<Event> findDeleteEvents(Pageable pageable);
}
