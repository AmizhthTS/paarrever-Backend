
package com.paarr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hypermarket_departments")
@Data
public class HypermarketDepartmentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String category;
    
    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "category_label")
    private String categoryLabel;

    private String header;

    @Column(name = "tamil_term")
    private String tamilTerm;

    @Column(name = "preferred_term")
    private String preferredTerm;

    @Column(name = "old_header_item")
    private String oldHeaderItem;

    private String badge;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Store AWS object key or external image URL
    @Column(columnDefinition = "TEXT")
    private String image;

    @Column(name = "display_order")
    private Integer displayOrder;

    private Boolean active = true;
}
