package com.paarr.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class HypermarketContactEnquiryModelDTO {
    private String id;
    private String subject;
    private String email;
    private String message;
    private Boolean rcsConsent;
    private String attachmentName;
    private String attachmentMimeType;
    private String attachmentUrl;
    private String status;
    private String internalNotes;
    private Instant submittedAt;
}
