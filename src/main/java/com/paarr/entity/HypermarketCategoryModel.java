
package com.paarr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hypermarket_categories")
@Data
public class HypermarketCategoryModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_code", unique = true, nullable = false, length = 50)
    private String categoryCode;
    
    private String categoryLabel;

    private String label;

    private String tamilLabel;

    private String subtitle;

    private String image;

    private String imageUrl;

    private String gradient;

    private String badgeBg;

    private String activeBorder;

    @Column(name = "display_order")
    private Integer displayOrder;

    private Boolean active = true;
}
