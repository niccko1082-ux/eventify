package org.eventify.models;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;


@Getter
@Setter
@ToString
@Table(name = "category")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@SoftDelete(columnName = "is_active", strategy = SoftDeleteType.ACTIVE )
public class Category {
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category", length = 60, nullable = false)
    private String category;

    @Column(name = "description", nullable = false)
    private String description;
}
