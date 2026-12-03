
package com.paarr.service;

import java.util.List;

import com.paarr.dto.HypermarketCategoryDTO;
import com.paarr.dto.HypermarketCategoryResponseDTO;

public interface HypermarketCategoryService {

    List<HypermarketCategoryResponseDTO> getAll(Boolean activeOnly);

    HypermarketCategoryResponseDTO getById(Long id);

    HypermarketCategoryResponseDTO create(HypermarketCategoryDTO dto);

    HypermarketCategoryResponseDTO update(Long id, HypermarketCategoryDTO dto);

    void delete(Long id);
}
