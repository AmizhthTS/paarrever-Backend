
package com.paarr.service.implementation;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paarr.dto.HypermarketCategoryDTO;
import com.paarr.dto.HypermarketCategoryResponseDTO;
import com.paarr.entity.HypermarketCategoryModel;
import com.paarr.exception.CategoryInUseException;
import com.paarr.repository.HypermarketCategoryRepository;
import com.paarr.repository.HypermarketDepartmentRepository;
import com.paarr.service.HypermarketCategoryService;
import com.paarr.util.AWSUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class HypermarketCategoryServiceImpl
        implements HypermarketCategoryService {

    private final HypermarketCategoryRepository categoryRepository;
    private final HypermarketDepartmentRepository departmentRepository;

    private final AWSUtil awsUtil;

    @Override
    @Transactional(readOnly = true)
    public List<HypermarketCategoryResponseDTO> getAll(Boolean activeOnly) {

        List<HypermarketCategoryModel> categories =
                Boolean.TRUE.equals(activeOnly)
                        ? categoryRepository.findByActiveTrueOrderByDisplayOrderAsc()
                        : categoryRepository.findAllByOrderByDisplayOrderAsc();

        return categories.stream()
                .map(this::constructResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public HypermarketCategoryResponseDTO getById(Long id) {

        HypermarketCategoryModel model = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found: " + id));

        return constructResponse(model);
    }

    @Override
    public HypermarketCategoryResponseDTO create(
            HypermarketCategoryDTO dto) {

        validateRequiredFields(dto);

        String categoryCode = dto.getCategoryCode()
                .trim().toUpperCase();

        if (categoryRepository.existsByCategoryCodeIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException(
                    "Category code already exists: " + categoryCode);
        }

        HypermarketCategoryModel model = new HypermarketCategoryModel();

        model.setCategoryCode(categoryCode);

        mapFields(dto, model);

        if (dto.getOrder() == null) {
            model.setDisplayOrder(
                    categoryRepository.findAll().stream()
                            .map(HypermarketCategoryModel::getDisplayOrder)
                            .filter(order -> order != null)
                            .max(Integer::compareTo)
                            .orElse(0) + 1);
        }

        model = categoryRepository.save(model);

        return constructResponse(model);
    }


    public HypermarketCategoryResponseDTO update(
            Long id, HypermarketCategoryDTO dto) {

        HypermarketCategoryModel model = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found: " + id));

        validateCategoryDetails(dto);

        if (dto.getCategoryCode() != null
                && !dto.getCategoryCode().isBlank()) {

            String categoryCode = dto.getCategoryCode()
                    .trim().toUpperCase();

            categoryRepository.findByCategoryCodeIgnoreCase(categoryCode)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new IllegalArgumentException(
                                "Category code already exists: " + categoryCode);
                    });

            model.setCategoryCode(categoryCode);
        }

        mapFields(dto, model);

        model = categoryRepository.save(model);

        return constructResponse(model);
    }

  
    public void delete(Long id) {

        HypermarketCategoryModel model = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found: " + id));

        long departmentCount =
                departmentRepository.countByCategoryIdAndActiveTrue(id);

        if (departmentCount > 0) {
            throw new CategoryInUseException(
                    "Cannot delete category '" + model.getCategoryCode()
                    + "'. " + departmentCount
                    + " departments are currently assigned to it. "
                    + "Please reassign them first.");
        }

        categoryRepository.delete(model);
    }

    private void validateRequiredFields(HypermarketCategoryDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (isBlank(dto.getCategoryCode())
                || !dto.getCategoryCode().trim().matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Valid category code is required");
        }

        validateCategoryDetails(dto);
    }

    private void validateCategoryDetails(HypermarketCategoryDTO dto) {

        if (isBlank(dto.getLabel())
                || isBlank(dto.getTamilLabel())
                || isBlank(dto.getSubtitle())) {
            throw new IllegalArgumentException(
                    "Label, Tamil label and subtitle are required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void mapFields(
            HypermarketCategoryDTO dto,
            HypermarketCategoryModel model) {

        model.setLabel(dto.getLabel());
        model.setTamilLabel(dto.getTamilLabel());
        model.setSubtitle(dto.getSubtitle());
        model.setGradient(dto.getGradient());
        model.setBadgeBg(dto.getBadgeBg());
        model.setActiveBorder(dto.getActiveBorder());
        model.setCategoryCode(dto.getCategoryCode());
        if (dto.getOrder() != null) {
            model.setDisplayOrder(dto.getOrder());
        }

        if (dto.getActive() != null) {
            model.setActive(dto.getActive());
        } else if (model.getActive() == null) {
            model.setActive(true);
        }

        if (dto.getImage() != null && !dto.getImage().isBlank()) {
            uploadImage(dto, model);
        } else if (dto.getImageUrl() != null
                && !dto.getImageUrl().isBlank()) {
            model.setImage(dto.getImageName());
            model.setImageUrl(dto.getImageUrl());
        }
    }


    private void uploadImage(
            HypermarketCategoryDTO dto,
            HypermarketCategoryModel model) {

        try {
            String base64 = dto.getImage();

            if (base64.contains(",")) {
                base64 = base64.substring(base64.indexOf(",") + 1);
            }

            byte[] imageBytes = Base64.getDecoder().decode(base64);

            String fileName = dto.getImageName();

            if (fileName == null || fileName.isBlank()) {
            	fileName = model.getCategoryCode() + ".jpg";
            }

            String extension = fileName.substring(
                    fileName.lastIndexOf('.') + 1);

            String key = awsUtil.saveFile(
                    new ByteArrayInputStream(imageBytes),
                    fileName,
                    extension,
                    "categories");

            model.setImage(key);
            model.setImageUrl(null);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Base64 image data");
        } catch (Exception e) {
            throw new RuntimeException("Category image upload failed", e);
        }
    }

    private HypermarketCategoryResponseDTO constructResponse(
            HypermarketCategoryModel model) {

        HypermarketCategoryResponseDTO dto =
                new HypermarketCategoryResponseDTO();

        dto.setId(model.getId());
        dto.setLabel(model.getLabel());
        dto.setCategoryCode(model.getCategoryCode());
        dto.setTamilLabel(model.getTamilLabel());
        dto.setSubtitle(model.getSubtitle());
        dto.setGradient(model.getGradient());
        dto.setBadgeBg(model.getBadgeBg());
        dto.setActiveBorder(model.getActiveBorder());
        dto.setOrder(model.getDisplayOrder());
        dto.setActive(model.getActive());
        dto.setImageName(model.getImage());
        String imageUrl = model.getImageUrl();

        if (model.getImage() != null && !model.getImage().isBlank()) {
            imageUrl = awsUtil.getpreSignedFile(
                    60, model.getImage(), "categories");
        }

      
        dto.setImageUrl(imageUrl);

        return dto;
    }
}
