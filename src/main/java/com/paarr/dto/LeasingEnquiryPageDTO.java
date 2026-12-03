
package com.paarr.dto;

import java.util.List;

import lombok.Data;

@Data
public class LeasingEnquiryPageDTO {

    private List<LeasingEnquiryListDTO> items;
    private PaginationDTO pagination;
}
