
package com.paarr.dto;

import lombok.Data;

@Data
public class EventDTO {

    private String id;
    private String title;
    private String category;
    private String date;
    private String venue;
    private String description;

    private byte[] image;
    private String imageName;

    private Boolean active;
    private Boolean registrationOpen;
}
