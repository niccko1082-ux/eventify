package org.eventify.Repository;

import org.eventify.models.Category;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query(value = "select * from category where is_active = false", nativeQuery = true)
    Slice<Category> findCategoryDeleted(Pageable pageable);
}
