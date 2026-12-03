
package com.paarr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.LeasingEnquiryDTO;
import com.paarr.dto.LeasingEnquiryPageDTO;
import com.paarr.dto.LeasingEnquiryResponseDTO;
import com.paarr.dto.LeasingEnquiryStatusDTO;
import com.paarr.service.LeasingEnquiryService;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class LeasingEnquiryController {

    @Autowired
    private LeasingEnquiryService leasingEnquiryService;

    // Public API - Submit leasing enquiry
    @PostMapping("/leasing/enquiries")
    public ResponseEntity<ApiResponse<LeasingEnquiryResponseDTO>> submit(
            @RequestBody LeasingEnquiryDTO dto) {

        LeasingEnquiryResponseDTO response =
                leasingEnquiryService.submit(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        true,
                        201,
                        "Enquiry received successfully. Our leasing team will be in touch within 24 hours.",
                        response
                )
        );
    }

    // Admin API - List and search leasing enquiries
    @GetMapping("/admin/leasing/enquiries")
    public ResponseEntity<ApiResponse<LeasingEnquiryPageDTO>> list(
            @RequestParam(defaultValue = "All") String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        LeasingEnquiryPageDTO response =
                leasingEnquiryService.list(status, search, page, limit);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        200,
                        "Leasing enquiries fetched successfully",
                        response
                )
        );
    }

    // Admin API - Update enquiry status
    @PatchMapping("/admin/leasing/enquiries/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable String id,
            @RequestBody LeasingEnquiryStatusDTO dto) {

        leasingEnquiryService.updateStatus(id, dto);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        200,
                        "Leasing enquiry status updated successfully",
                        null
                )
        );
    }
}
