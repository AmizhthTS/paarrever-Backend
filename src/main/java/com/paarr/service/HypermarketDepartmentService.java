
package com.paarr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.paarr.dto.HypermarketDepartmentDTO;

public interface HypermarketDepartmentService {

	Page<HypermarketDepartmentDTO> list(
	        Long categoryId, boolean activeOnly, String search, Pageable pageable);

	    HypermarketDepartmentDTO get(Integer id);

	    HypermarketDepartmentDTO save(HypermarketDepartmentDTO dto);

	    void delete(Integer id);
}
