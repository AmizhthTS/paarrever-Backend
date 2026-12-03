
package com.paarr.service.implementation;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.paarr.dto.EventDTO;
import com.paarr.dto.EventResponseDTO;
import com.paarr.entity.EventModel;
import com.paarr.repository.EventRepository;
import com.paarr.service.EventService;
import com.paarr.util.AWSUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EventServiceImpl implements EventService {

    private static final String AWS_FOLDER = "events";

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private AWSUtil awsUtil;

    @Override
    public EventResponseDTO save(EventDTO dto) {

        EventModel model;
        boolean isNew = dto.getId() == null || dto.getId().isEmpty();

        if (isNew) {
            model = new EventModel();
            model.setId("evt-" + UUID.randomUUID().toString().substring(0, 8));
            model.setActive(true);
            model.setRegistrationOpen(false);
        } else {
            model = eventRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Event not found"));
        }

        String image = model.getImage();

        if (dto.getImage() != null && dto.getImage().length > 0
                && !Arrays.equals(dto.getImage(), "something".getBytes())) {

            if (dto.getImageName() == null || dto.getImageName().trim().isEmpty()
                    || !dto.getImageName().contains(".")) {
                throw new RuntimeException("Invalid file name");
            }

            ByteArrayInputStream sizeStream = new ByteArrayInputStream(dto.getImage());

            try {
                if (!awsUtil.checkFileSize(sizeStream)) {
                    throw new RuntimeException("Invalid file size");
                }
            } catch (Exception e) {
                throw new RuntimeException("Invalid file size");
            }

            String fullFileName = dto.getImageName();
            int extensionIndex = fullFileName.lastIndexOf(".");

            String fileName = fullFileName.substring(0, extensionIndex);
            String fileFormat = fullFileName.substring(extensionIndex + 1);

            ByteArrayInputStream uploadStream = new ByteArrayInputStream(dto.getImage());

            try {
                image = awsUtil.saveFile(uploadStream, fileName, fileFormat, "category");
            } catch (Exception e) {
                throw new RuntimeException("File upload failed");
            }

            if (image == null || image.isEmpty()) {
                throw new RuntimeException("File upload failed");
            }

            if (model.getImage() != null && !model.getImage().isEmpty()) {
                try {
                    awsUtil.copyAndTrashBucketObject(
                            model.getImage(), model.getImage(), "category");
                } catch (Exception e) {
                    log.warn("Previous event image could not be archived: {}",
                            model.getImage());
                }
            }
        }

        if (dto.getTitle() != null) {
            model.setTitle(dto.getTitle());
        }

        if (dto.getCategory() != null) {
            model.setCategory(dto.getCategory());
        }

        if (dto.getDate() != null) {
            model.setDate(dto.getDate());
        }

        if (dto.getVenue() != null) {
            model.setVenue(dto.getVenue());
        }

        if (dto.getDescription() != null) {
            model.setDescription(dto.getDescription());
        }

        model.setImage(image);

        if (dto.getActive() != null) {
            model.setActive(dto.getActive());
        }

        if (dto.getRegistrationOpen() != null) {
            model.setRegistrationOpen(dto.getRegistrationOpen());
        }

        model = eventRepository.save(model);

        return constructResponse(model);
    }

    @Override
    public List<EventResponseDTO> list(String category, boolean activeOnly) {

        List<EventModel> eventList;

        boolean allCategories = category == null
                || category.trim().isEmpty()
                || category.equalsIgnoreCase("All");

        if (allCategories && activeOnly) {
            eventList = eventRepository.findByActiveTrue();
        } else if (allCategories) {
            eventList = eventRepository.findAll();
        } else if (activeOnly) {
            eventList = eventRepository
                    .findByCategoryIgnoreCaseAndActiveTrue(category);
        } else {
            eventList = eventRepository.findByCategoryIgnoreCase(category);
        }

        return eventList.stream()
                .map(this::constructResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EventResponseDTO get(String id) {

        EventModel model = eventRepository.findById(id)
                .filter(event -> Boolean.TRUE.equals(event.getActive()))
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return constructResponse(model);
    }

    @Override
    public void delete(String id) {

        EventModel model = eventRepository.findById(id)
                .filter(event -> Boolean.TRUE.equals(event.getActive()))
                .orElseThrow(() -> new RuntimeException("Event not found"));

        model.setActive(false);
        eventRepository.save(model);
    }

    private EventResponseDTO constructResponse(EventModel model) {

        EventResponseDTO dto = new EventResponseDTO();

        dto.setId(model.getId());
        dto.setTitle(model.getTitle());
        dto.setCategory(model.getCategory());
        dto.setDate(model.getDate());
        dto.setVenue(model.getVenue());
        dto.setDescription(model.getDescription());
        dto.setActive(model.getActive());
        dto.setRegistrationOpen(model.getRegistrationOpen());
        dto.setImageName(model.getImage());
        if (model.getImage() != null && !model.getImage().isEmpty()) {

            String imageUrl = awsUtil.getpreSignedFile(
                    5, model.getImage(), "category");

            if (                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            imageUrl != null && !imageUrl.isEmpty()) {
                dto.setImageUrl(imageUrl);
            } else {
                log.warn("Get event image URL failed: {}", model.getImage());
            }
        }

        return dto;
    }
}
