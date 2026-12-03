
package com.paarr.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class LeasingEnquiryListDTO {

    private String id;
    private String name;
    private String brand;
    private String email;
    private String phone;
    private String category;
    private String size;
    private String notes;
    private Instant submittedAt;
    private String status;
    private String internalNotes;
}
