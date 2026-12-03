
package com.paarr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.HypermarketDepartmentDTO;
import com.paarr.service.HypermarketDepartmentService;

@RestController
@RequestMapping("/api/v1/hypermarket/departments")
@CrossOrigin(origins = "*")
public class HypermarketDepartmentController {

    @Autowired
    private HypermarketDepartmentService hypermarketDepartmentService;

    // Public API - List departments
	@GetMapping
	public ResponseEntity<ApiResponse<Page<HypermarketDepartmentDTO>>> list(
			@RequestParam(required = false) Long categoryId, @RequestParam(defaultValue = "true") boolean activeOnly,
			@RequestParam(required = false) String search, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("displayOrder").ascending());

		Page<HypermarketDepartmentDTO> departments = hypermarketDepartmentService.list(categoryId, activeOnly, search,
				pageable);
		return ResponseEntity.ok(new ApiResponse<>(true, 200, "Departments fetched successfully", departments));
	}

    // Public API - Get department by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HypermarketDepartmentDTO>> get(
            @PathVariable Integer id) {

    	HypermarketDepartmentDTO department = hypermarketDepartmentService.get(id);
        return ResponseEntity.ok( new ApiResponse<>(true, 200,"Department fetched successfully",  department));
    }

    // Admin API - Create department
    @PostMapping
    public ResponseEntity<ApiResponse<HypermarketDepartmentDTO>> save(
            @RequestBody HypermarketDepartmentDTO dto) {

        dto.setId(null);

        HypermarketDepartmentDTO department = hypermarketDepartmentService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
                        true, 201,
                        "Department created successfully",
                        department));
    }

    // Admin API - Update department
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HypermarketDepartmentDTO>> update(
            @PathVariable Integer id,
            @RequestBody HypermarketDepartmentDTO dto) {

        dto.setId(id);

        HypermarketDepartmentDTO department =
                hypermarketDepartmentService.save(dto);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200,
                        "Department updated successfully",
                        department));
    }

    // Admin API - Delete department
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Integer id) {

        hypermarketDepartmentService.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200,
                        "Department deleted successfully",
                        null));
    }
}
