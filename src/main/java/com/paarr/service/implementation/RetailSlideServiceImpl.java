
package com.paarr.service.implementation;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.paarr.dto.RetailSlideDTO;
import com.paarr.dto.RetailSlideResponseDTO;
import com.paarr.entity.RetailSlideModel;
import com.paarr.repository.RetailSlideRepository;
import com.paarr.service.RetailSlideService;
import com.paarr.util.AWSUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RetailSlideServiceImpl implements RetailSlideService {


    @Autowired
    private RetailSlideRepository retailSlideRepository;

    @Autowired
    private AWSUtil awsUtil;

    @Override
    public RetailSlideResponseDTO save(RetailSlideDTO dto) {

        RetailSlideModel model;

        if (dto.getId() != null && dto.getId() > 0) {
            model = retailSlideRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Retail slide not found"));
        } else {
            model = new RetailSlideModel();
            model.setActive(true);
        }

        String image = model.getImage();

        if (dto.getImage() != null && dto.getImage().length > 0
                && !Arrays.equals(dto.getImage(), "something".getBytes())) {

            ByteArrayInputStream targetStream = new ByteArrayInputStream(dto.getImage());

            try {
                if (!awsUtil.checkFileSize(targetStream)) {
                    throw new RuntimeException("Invalid file size");
                }
            } catch (Exception e) {
                throw new RuntimeException("Invalid file size");
            }

            if (dto.getImageName() == null || dto.getImageName().isEmpty()
                    || !dto.getImageName().contains(".")) {
                throw new RuntimeException("Invalid file name");
            }

            String fullFileName = dto.getImageName();
            int extensionIndex = fullFileName.lastIndexOf(".");

            String fileName = fullFileName.substring(0, extensionIndex);
            String fileFormat = fullFileName.substring(extensionIndex + 1);

            try {
                image = awsUtil.saveFile(targetStream, fileName, fileFormat, "category");
            } catch (Exception e) {
                throw new RuntimeException("File upload failed");
            }

            if (image == null || image.isEmpty()) {
                throw new RuntimeException("File upload failed");
            }

            // Archive the previous image after the new image is uploaded.
            if (model.getImage() != null && !model.getImage().isEmpty()) {
                try {
                    awsUtil.copyAndTrashBucketObject(
                            model.getImage(), model.getImage(), "category");
                } catch (Exception e) {
                    log.warn("Previous retail slide image could not be archived: {}",
                            model.getImage());
                }
            }
        }

        model.setLabel(dto.getLabel());
        model.setTitle(dto.getTitle());
        model.setTitleHighlight(dto.getTitleHighlight());
        model.setDescription(dto.getDescription());
        model.setImage(image);
        model.setDisplayOrder(dto.getOrder());

        // Active is only changed when explicitly supplied.
        if (dto.getActive() != null) {
            model.setActive(dto.getActive());
        }

        model = retailSlideRepository.save(model);

        return constructResponse(model);
    }

    @Override
    public List<RetailSlideResponseDTO> list(boolean activeOnly) {

        List<RetailSlideModel> slideList;

        if (activeOnly) {
            slideList = retailSlideRepository.findByActiveTrueOrderByDisplayOrderAsc();
        } else {
            slideList = retailSlideRepository.findAllByOrderByDisplayOrderAsc();
        }

        return slideList.stream()
                .map(this::constructResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RetailSlideResponseDTO get(Long id) {

        RetailSlideModel model = retailSlideRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Retail slide not found");
        }

        return constructResponse(model);
    }

    @Override
    public void delete(Long id) {

        RetailSlideModel model = retailSlideRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Retail slide not found");
        }

        // Soft delete, same approach as Category.
        model.setActive(false);
        retailSlideRepository.save(model);
    }


    private RetailSlideResponseDTO constructResponse(RetailSlideModel model) {

        RetailSlideResponseDTO dto = new RetailSlideResponseDTO();

        dto.setId(model.getId());
        dto.setLabel(model.getLabel());
        dto.setTitle(model.getTitle());
        dto.setTitleHighlight(model.getTitleHighlight());
        dto.setDescription(model.getDescription());
        dto.setActive(model.getActive());
        dto.setOrder(model.getDisplayOrder());
dto.setImageName(model.getImage());
        if (model.getImage() != null && !model.getImage().isEmpty()) {

            String imageUrl = awsUtil.getpreSignedFile(5, model.getImage(), "category");

            if (imageUrl != null && !imageUrl.isEmpty()) {
                dto.setImageUrl(imageUrl);
            } else {
                log.warn("Get retail slide image URL failed: {}", model.getImage());
            }
        }

        return dto;
    }
}
