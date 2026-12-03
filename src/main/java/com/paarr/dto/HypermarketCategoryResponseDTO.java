
package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketCategoryResponseDTO {

    private Long id;

    private String categoryCode;
    
    private Long categoryId;
    

    private String label;

    private String tamilLabel;

    private String subtitle;

    private String image;

    private String imageUrl;

    private String gradient;

    private String badgeBg;

    private String activeBorder;

    private Integer order;

    private Boolean active;
    private String imageName;
}
