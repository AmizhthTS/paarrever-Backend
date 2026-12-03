
package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketDepartmentResponseDTO {

    private Integer id;
    private String category;
    private String categoryLabel;
    private String header;
    private String tamilTerm;
    private String preferredTerm;
    private String oldHeaderItem;
    private String badge;
    private String description;
    private String image;
    private String imageUrl;
    private Integer order;
    private Boolean active;
}
