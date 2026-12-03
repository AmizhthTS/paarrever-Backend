
package com.paarr.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "leasing_enquiries")
@Data
public class LeasingEnquiryModel {

    @Id
    private String id;

    private String name;

    private String brand;

    private String email;

    private String phone;

    private String category;

    private String size;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    private String status;

    @Column(name = "internal_notes", columnDefinition = "TEXT")
    private String internalNotes;
}
