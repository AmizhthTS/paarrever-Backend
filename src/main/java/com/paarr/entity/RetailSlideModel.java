
package com.paarr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "retail_carousel_slides")
@Data
public class RetailSlideModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String label;

    private String title;

    @Column(name = "title_highlight")
    private String titleHighlight;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String image;

    private Boolean active = true;

    @Column(name = "display_order")
    private Integer displayOrder;
}
