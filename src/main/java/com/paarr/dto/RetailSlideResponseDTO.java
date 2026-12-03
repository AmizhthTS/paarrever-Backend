
package com.paarr.dto;

import lombok.Data;

@Data
public class RetailSlideResponseDTO {

    private Long id;
    private String label;
    private String title;
    private String titleHighlight;
    private String description;
    private String image;
    private Boolean active;
    private Integer order;
   private String imageUrl;
   private String imageName;
}
