package com.paarr.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.paarr.dto.*;
import com.paarr.service.implementation.HypermarketContactEnquiryService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HypermarketContactEnquiryController {
    private final HypermarketContactEnquiryService service;
    @PostMapping("/contact/enquiries")
    public ResponseEntity<ApiResponse<HypermarketContactEnquiryModelDTO>> submit(@RequestBody HypermarketContactEnquiryDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, 201, "Contact enquiry submitted successfully", service.submit(dto)));
    }
    @GetMapping("/admin/contact/enquiries")
    public ResponseEntity<ApiResponse<HypermarketContactEnquiryPageDTO>> list(@RequestParam(required=false) String status, @RequestParam(required=false) String subject, @RequestParam(required=false) String search, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int limit) {
        return ResponseEntity.ok(new ApiResponse<>(true, 200, "Contact enquiries fetched successfully", service.list(status, subject, search, page, limit)));
    }
    @GetMapping("/admin/contact/enquiries/{id}")
    public ResponseEntity<ApiResponse<HypermarketContactEnquiryModelDTO>> get(@PathVariable String id) { return ResponseEntity.ok(new ApiResponse<>(true, 200, "Contact enquiry fetched successfully", service.get(id))); }
    @PatchMapping("/admin/contact/enquiries/{id}/status")
    public ResponseEntity<ApiResponse<HypermarketContactEnquiryModelDTO>> update(@PathVariable String id, @RequestBody HypermarketContactEnquiryStatusDTO dto) { return ResponseEntity.ok(new ApiResponse<>(true, 200, "Contact enquiry status updated", service.update(id, dto))); }
    @DeleteMapping("/admin/contact/enquiries/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) { service.delete(id); return ResponseEntity.ok(new ApiResponse<>(true, 200, "Contact enquiry deleted successfully", null)); }
}
