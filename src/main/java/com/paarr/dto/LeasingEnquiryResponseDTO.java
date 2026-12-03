
package com.paarr.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class LeasingEnquiryResponseDTO {

    private String id;
    private Instant submittedAt;
    private String status;
}
