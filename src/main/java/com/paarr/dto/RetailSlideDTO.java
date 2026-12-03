
package com.paarr.dto;

import lombok.Data;

@Data
public class RetailSlideDTO {

    private Long id;
    private String label;
    private String title;
    private String titleHighlight;
    private String description;

    // Image upload data (Base64 when sent in JSON)
    private byte[] image;
    private String imageName;

    private Boolean active;
    private Integer order;
}
