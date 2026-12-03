
package com.paarr.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.paarr.dto.HypermarketCategoryDTO;
import com.paarr.dto.HypermarketCategoryResponseDTO;
import com.paarr.service.HypermarketCategoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/hypermarket/categories")
@RequiredArgsConstructor
public class HypermarketCategoryController {

    private final HypermarketCategoryService categoryService;

	@GetMapping
	public ResponseEntity<ApiResponse<List<HypermarketCategoryResponseDTO>>> getAll(
			@RequestParam(required = false) Boolean activeOnly) {

		return ResponseEntity.ok(
				new ApiResponse<>(true, 200, "Categories fetched successfully", categoryService.getAll(activeOnly)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<HypermarketCategoryResponseDTO>> getById(@PathVariable Long id) {

		return ResponseEntity
				.ok(new ApiResponse<>(true, 200, "Category fetched successfully", categoryService.getById(id)));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<HypermarketCategoryResponseDTO>> create(@RequestBody HypermarketCategoryDTO dto) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, 201, "Category group created successfully", categoryService.create(dto)));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<HypermarketCategoryResponseDTO>> update(@PathVariable Long id,
			@RequestBody HypermarketCategoryDTO dto) {

		return ResponseEntity.ok(
				new ApiResponse<>(true, 200, "Category group updated successfully", categoryService.update(id, dto)));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {

		categoryService.delete(id);

		return ResponseEntity.ok(new ApiResponse<>(true, 200, "Category group deleted successfully", null));
	}

}
