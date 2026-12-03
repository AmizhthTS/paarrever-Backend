
package com.paarr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hypermarket_offers")
@Data
public class HypermarketOfferModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String badge;

    private String title;

    private String highlight;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean active = true;

    @Column(name = "display_order")
    private Integer displayOrder;
}
