
package com.paarr.service.implementation;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.paarr.dto.HypermarketDepartmentDTO;
import com.paarr.entity.HypermarketCategoryModel;
import com.paarr.entity.HypermarketDepartmentModel;
import com.paarr.repository.HypermarketCategoryRepository;
import com.paarr.repository.HypermarketDepartmentRepository;
import com.paarr.service.HypermarketDepartmentService;
import com.paarr.util.AWSUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class HypermarketDepartmentServiceImpl
        implements HypermarketDepartmentService {

    private static final String AWS_FOLDER = "departments";

    @Autowired
    private HypermarketDepartmentRepository hypermarketDepartmentRepository;
    
    @Autowired
    private HypermarketCategoryRepository hypermarketCategoryRepository;

    @Autowired
    private AWSUtil awsUtil;


	@Override
	public Page<HypermarketDepartmentDTO> list(Long categoryId, boolean activeOnly, String search, Pageable pageable) {

		Page<HypermarketDepartmentModel> departments;

		if (categoryId != null && activeOnly) {
			departments = hypermarketDepartmentRepository.findByCategoryIdAndActiveTrue(categoryId, pageable);
		} else if (categoryId != null) {
			departments = hypermarketDepartmentRepository.findByCategoryId(categoryId, pageable);
		} else if (activeOnly) {
			departments = hypermarketDepartmentRepository.findByActiveTrue(pageable);
		} else {
			departments = hypermarketDepartmentRepository.findAllBy(pageable);
		}

		if (search != null && !search.trim().isEmpty()) {
			String searchText = search.trim().toLowerCase();

			List<HypermarketDepartmentDTO> filtered = departments.getContent().stream()
					.filter(model -> contains(model.getHeader(), searchText)
							|| contains(model.getTamilTerm(), searchText)
							|| contains(model.getPreferredTerm(), searchText)
							|| contains(model.getDescription(), searchText)
							|| contains(model.getOldHeaderItem(), searchText))
					.map(this::constructResponse).collect(Collectors.toList());

			return new PageImpl<>(filtered, pageable, filtered.size());
		}

		return departments.map(this::constructResponse);
	}


    @Override
    public HypermarketDepartmentDTO get(Integer id) {

        HypermarketDepartmentModel model =
                hypermarketDepartmentRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Department not found");
        }

        return constructResponse(model);
    }


@Override
public HypermarketDepartmentDTO save(HypermarketDepartmentDTO dto) {

    HypermarketDepartmentModel model;

    if (dto.getId() != null && dto.getId() > 0) {
        model = hypermarketDepartmentRepository.findById(dto.getId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));
    } else {
        model = new HypermarketDepartmentModel();
        model.setActive(true);
    }

    String image = model.getImage();

    if (dto.getImage() != null && dto.getImage().length > 0) {

        if (dto.getImageName() == null
                || dto.getImageName().isEmpty()
                || !dto.getImageName().contains(".")) {
            throw new RuntimeException("Invalid file name");
        }

        ByteArrayInputStream sizeStream =
                new ByteArrayInputStream(dto.getImage());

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

        try {
            image = awsUtil.saveFile(
                    new ByteArrayInputStream(dto.getImage()),
                    fileName,
                    fileFormat,
                    AWS_FOLDER
            );
        } catch (Exception e) {
            log.error("Department image upload failed", e);
            throw new RuntimeException("File upload failed");
        }

        if (image == null || image.isEmpty()) {
            throw new RuntimeException("File upload failed");
        }

        if (model.getImage() != null
                && !model.getImage().isEmpty()
                && !model.getImage().startsWith("http")) {
            try {
                awsUtil.copyAndTrashBucketObject(
                        model.getImage(), model.getImage(), AWS_FOLDER);
            } catch (Exception e) {
                log.warn("Previous department image could not be archived: {}",
                        model.getImage());
            }
        }

    } else if (dto.getImageUrl() != null
            && !dto.getImageUrl().trim().isEmpty()) {

        image = dto.getImageUrl();
    }

    if (dto.getCategoryId() != null) {

        HypermarketCategoryModel category =
                hypermarketCategoryRepository.findById(dto.getCategoryId())
                        .orElseThrow(() ->
                                new RuntimeException("Category not found"));

        model.setCategoryId(category.getId());
        model.setCategoryLabel(category.getLabel());

    } else if (model.getCategoryId() == null) {
        throw new IllegalArgumentException("Category ID is required");
    }

    model.setHeader(dto.getHeader());
    model.setTamilTerm(dto.getTamilTerm());
    model.setPreferredTerm(dto.getPreferredTerm());
    model.setOldHeaderItem(dto.getOldHeaderItem());
    model.setBadge(dto.getBadge());
    model.setDescription(dto.getDescription());
    model.setImage(image);

    if (dto.getOrder() != null) {
        model.setDisplayOrder(dto.getOrder());
    }

    if (dto.getActive() != null) {
        model.setActive(dto.getActive());
    }

    model = hypermarketDepartmentRepository.save(model);

    return constructResponse(model);
}


    @Override
    public void delete(Integer id) {

        HypermarketDepartmentModel model =
                hypermarketDepartmentRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Department not found");
        }

        model.setActive(false);
        hypermarketDepartmentRepository.save(model);
    }

    private HypermarketDepartmentDTO constructResponse(
            HypermarketDepartmentModel model) {

        HypermarketDepartmentDTO dto = new HypermarketDepartmentDTO();
        dto.setId(model.getId());
        dto.setCategoryId(model.getCategoryId());
        dto.setCategoryLabel(model.getCategoryLabel());

        hypermarketCategoryRepository.findById(model.getCategoryId())
                .ifPresent(category ->
                        dto.setCategoryCode(category.getCategoryCode()));
        dto.setHeader(model.getHeader());
        dto.setTamilTerm(model.getTamilTerm());
        dto.setPreferredTerm(model.getPreferredTerm());
        dto.setOldHeaderItem(model.getOldHeaderItem());
        dto.setBadge(model.getBadge());
        dto.setDescription(model.getDescription());
        dto.setOrder(model.getDisplayOrder());
        dto.setActive(model.getActive());
        dto.setImageName(model.getImage());
        if (model.getImage() != null && !model.getImage().isEmpty()) {

            if (model.getImage().startsWith("http")) {
                dto.setImageUrl(model.getImage());
            } else {
                String imageUrl = awsUtil.getpreSignedFile(
                        5, model.getImage(), AWS_FOLDER);

                if (imageUrl != null && !imageUrl.isEmpty()) {
                    dto.setImageUrl(imageUrl);
                } else {
                    log.warn("Get department image URL failed: {}",
                            model.getImage());
                }
            }
        }

        return dto;
    }

    private boolean contains(String value, String search) {
        return value != null && value.toLowerCase().contains(search);
    }
}
