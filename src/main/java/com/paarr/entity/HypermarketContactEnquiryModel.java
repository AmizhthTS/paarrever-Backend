package com.paarr.entity;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "hypermarket_contact_enquiries")
@Data
public class HypermarketContactEnquiryModel {
    @Id private String id;
    @Column(nullable = false) private String subject;
    @Column(nullable = false) private String email;
    @Column(nullable = false, columnDefinition = "TEXT") private String message;
    private Boolean rcsConsent;
    private String attachmentName;
    private String attachmentMimeType;
    @Column(length = 2048) private String attachmentUrl;
    @Column(nullable = false) private String status;
    @Column(columnDefinition = "TEXT") private String internalNotes;
    @Column(nullable = false) private Instant submittedAt;
}
