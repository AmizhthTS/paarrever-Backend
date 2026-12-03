
package com.paarr.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.bind.annotation.RestController;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.HypermarketOfferDTO;
import com.paarr.dto.HypermarketOfferResponseDTO;
import com.paarr.service.HypermarketOfferService;

@RestController
@RequestMapping("/api/v1/cms/hypermarket-offers")
@CrossOrigin(origins = "*")
public class HypermarketOfferController {

    @Autowired
    private HypermarketOfferService hypermarketOfferService;

    // Public API - List offers
    @GetMapping
    public ResponseEntity<ApiResponse<List<HypermarketOfferResponseDTO>>> list() {

        List<HypermarketOfferResponseDTO> offers =
                hypermarketOfferService.list(true);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Hypermarket offers fetched successfully", offers));
    }

    // Admin API - Create offer
    @PostMapping
    public ResponseEntity<ApiResponse<HypermarketOfferResponseDTO>> save(
            @RequestBody HypermarketOfferDTO dto) {

        dto.setId(null);

        HypermarketOfferResponseDTO savedOffer =
                hypermarketOfferService.save(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        true, 201, "Hypermarket offer created successfully", savedOffer));
    }

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<HypermarketOfferResponseDTO>> get(@PathVariable Long id) {

		HypermarketOfferResponseDTO offer = hypermarketOfferService.get(id);

		return ResponseEntity.ok(new ApiResponse<>(true, 200, "Hypermarket offer fetched successfully", offer));
	}


    // Admin API - Update offer (additional endpoint)
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HypermarketOfferResponseDTO>> update(
            @PathVariable Long id,
            @RequestBody HypermarketOfferDTO dto) {

        dto.setId(id);

        HypermarketOfferResponseDTO updatedOffer =
                hypermarketOfferService.save(dto);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Hypermarket offer updated successfully", updatedOffer));
    }

    // Admin API - Delete offer (additional endpoint)
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {

        hypermarketOfferService.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Hypermarket offer deleted successfully", null));
    }
    
}
