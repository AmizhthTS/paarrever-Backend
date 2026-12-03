
package com.paarr.service;

import java.util.List;

import com.paarr.dto.RetailSlideDTO;
import com.paarr.dto.RetailSlideResponseDTO;

public interface RetailSlideService {

    RetailSlideResponseDTO save(RetailSlideDTO retailSlideDTO);

    List<RetailSlideResponseDTO> list(boolean activeOnly);

    RetailSlideResponseDTO get(Long id);

    void delete(Long id);
}
