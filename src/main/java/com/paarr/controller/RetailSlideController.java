
package com.paarr.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.RetailSlideDTO;
import com.paarr.dto.RetailSlideResponseDTO;
import com.paarr.service.RetailSlideService;

@RestController
@RequestMapping("/api/v1/cms/retail-slides")
@CrossOrigin(origins = "*")
public class RetailSlideController {

    @Autowired
    private RetailSlideService retailSlideService;

    // Public API - List slides
    @GetMapping
    public ResponseEntity<ApiResponse<List<RetailSlideResponseDTO>>> list(
            @RequestParam(defaultValue = "true") boolean activeOnly) {

        List<RetailSlideResponseDTO> slides = retailSlideService.list(activeOnly);

        return ResponseEntity.ok(
                new ApiResponse<>(true, 200, "Retail slides fetched successfully", slides));
    }

    // Admin API - Create slide
    @PostMapping
    public ResponseEntity<ApiResponse<RetailSlideResponseDTO>> save(
            @RequestBody RetailSlideDTO retailSlideDTO) {

        retailSlideDTO.setId(null);

        RetailSlideResponseDTO savedSlide = retailSlideService.save(retailSlideDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(true, 201, "Retail slide created successfully", savedSlide));
    }

    // Admin API - Update slide
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RetailSlideResponseDTO>> update(
            @PathVariable Long id,
            @RequestBody RetailSlideDTO retailSlideDTO) {

        retailSlideDTO.setId(id);

        RetailSlideResponseDTO updatedSlide = retailSlideService.save(retailSlideDTO);

        return ResponseEntity.ok(
                new ApiResponse<>(true, 200, "Retail slide updated successfully", updatedSlide));
    }

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<RetailSlideResponseDTO>> get(@PathVariable Long id) {

		RetailSlideResponseDTO slide = retailSlideService.get(id);

		return ResponseEntity.ok(new ApiResponse<>(true, 200, "Retail slide fetched successfully", slide));
	}


    // Admin API - Delete slide
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {

        retailSlideService.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true, 200, "Slide deleted successfully", null));
    }
}
