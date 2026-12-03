
package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketCategoryDTO {

    private String categoryCode;

    private String label;

    private String tamilLabel;

    private String subtitle;

    private String image;

    private String imageName;

    private String imageUrl;

    private String gradient;

    private String badgeBg;

    private String activeBorder;

    private Integer order;

    private Boolean active;
}
