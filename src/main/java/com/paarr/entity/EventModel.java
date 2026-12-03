
package com.paarr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "public_events")
@Data
public class EventModel {

    @Id
    private String id;

    private String title;

    private String category;

    @Column(name = "event_date")
    private String date;

    private String venue;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String image;

    private Boolean active = true;

    @Column(name = "registration_open")
    private Boolean registrationOpen = false;
}
