
package com.paarr.dto;

import lombok.Data;

@Data
public class EventResponseDTO {

    private String id;
    private String title;
    private String category;
    private String date;
    private String venue;
    private String description;
    private String image;
    private Boolean active;
    private Boolean registrationOpen;
    private String imageUrl;
    private String imageName;
}
