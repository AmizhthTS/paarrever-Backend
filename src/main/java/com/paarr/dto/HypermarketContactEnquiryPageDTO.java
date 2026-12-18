package com.paarr.dto;

import java.util.List;
import lombok.Data;

@Data
public class HypermarketContactEnquiryPageDTO {
    private List<HypermarketContactEnquiryModelDTO> items;
    private PaginationDTO pagination;
}
