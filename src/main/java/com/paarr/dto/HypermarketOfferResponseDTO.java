
package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketOfferResponseDTO {

    private Long id;
    private String badge;
    private String title;
    private String highlight;
    private String description;
    private Boolean active;
    private Integer order;
}
