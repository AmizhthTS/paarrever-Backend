
package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketDepartmentDTO {

    private Integer id;
    private String category;
    private Long categoryId;
    private String categoryCode;
    private String header;
    private String tamilTerm;
    private String preferredTerm;
    private String oldHeaderItem;
    private String badge;
    private String description;
    private String categoryLabel;

    // Base64 image data for AWS upload
    private byte[] image;
    private String imageName;

    // Optional externally hosted image URL
    private String imageUrl;

    private Integer order;
    private Boolean active;
}
