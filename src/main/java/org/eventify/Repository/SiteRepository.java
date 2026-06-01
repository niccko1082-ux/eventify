package org.eventify.Repository;

import org.eventify.models.Site;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {

    Page<Site> findBySiteNameContainingIgnoreCase(String siteName, Pageable pageable);

    @Query(value = "select * from site where is_active = false", nativeQuery = true)
    Slice<Site> findDeletedSites(Pageable pageable);
}
