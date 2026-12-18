package com.paarr.dto;

import lombok.Data;

@Data
public class HypermarketContactEnquiryDTO {
    private String subject;
    private String email;
    private String message;
    private Boolean rcsConsent;
    private String attachmentName;
    private String attachmentMimeType;
    private String attachment;
    private String attachmentUrl;
}
