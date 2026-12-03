
package com.paarr.service.implementation;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.paarr.dto.LeasingEnquiryDTO;
import com.paarr.dto.LeasingEnquiryListDTO;
import com.paarr.dto.LeasingEnquiryPageDTO;
import com.paarr.dto.LeasingEnquiryResponseDTO;
import com.paarr.dto.LeasingEnquiryStatusDTO;
import com.paarr.dto.PaginationDTO;
import com.paarr.entity.LeasingEnquiryModel;
import com.paarr.repository.LeasingEnquiryRepository;
import com.paarr.service.LeasingEnquiryService;

@Service
public class LeasingEnquiryServiceImpl implements LeasingEnquiryService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "New", "Contacted", "In Review", "Approved", "Archived"
    );

    @Autowired
    private LeasingEnquiryRepository leasingEnquiryRepository;

    @Override
    public LeasingEnquiryResponseDTO submit(LeasingEnquiryDTO dto) {

        LeasingEnquiryModel model = new LeasingEnquiryModel();

        model.setId("lease-enq-" + System.currentTimeMillis());
        model.setName(dto.getName());
        model.setBrand(dto.getBrand());
        model.setEmail(dto.getEmail());
        model.setPhone(dto.getPhone());
        model.setCategory(dto.getCategory());
        model.setSize(dto.getSize());
        model.setNotes(dto.getNotes());
        model.setSubmittedAt(Instant.now());
        model.setStatus("New");

        model = leasingEnquiryRepository.save(model);

        LeasingEnquiryResponseDTO response = new LeasingEnquiryResponseDTO();

        response.setId(model.getId());
        response.setSubmittedAt(model.getSubmittedAt());
        response.setStatus(model.getStatus());

        return response;
    }

    @Override
    public LeasingEnquiryPageDTO list(
            String status, String search, int page, int limit) {

        int pageNumber = Math.max(page - 1, 0);
        int pageSize = limit > 0 ? Math.min(limit, 100) : 20;

        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                Sort.by(Sort.Direction.DESC, "submittedAt")
        );

        Specification<LeasingEnquiryModel> specification =
                (root, query, cb) -> cb.conjunction();

        if (status != null && !status.trim().isEmpty()
                && !status.equalsIgnoreCase("All")) {

            if (!VALID_STATUSES.contains(status)) {
                throw new RuntimeException("Invalid enquiry status");
            }

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("status"), status)
            );
        }

        if (search != null && !search.trim().isEmpty()) {

            String searchValue = "%" + search.trim().toLowerCase() + "%";

            specification = specification.and(
                    (root, query, cb) -> cb.or(
                            cb.like(cb.lower(root.get("name")), searchValue),
                            cb.like(cb.lower(root.get("brand")), searchValue),
                            cb.like(cb.lower(root.get("email")), searchValue),
                            cb.like(cb.lower(root.get("phone")), searchValue)
                    )
            );
        }

        Page<LeasingEnquiryModel> result =
                leasingEnquiryRepository.findAll(specification, pageable);

        List<LeasingEnquiryListDTO> items = result.getContent()
                .stream()
                .map(this::constructResponse)
                .collect(Collectors.toList());

        PaginationDTO pagination = new PaginationDTO();

        pagination.setTotal(result.getTotalElements());
        pagination.setPage(page);
        pagination.setLimit(pageSize);
        pagination.setTotalPages(result.getTotalPages());

        LeasingEnquiryPageDTO response = new LeasingEnquiryPageDTO();

        response.setItems(items);
        response.setPagination(pagination);

        return response;
    }

    @Override
    public void updateStatus(String id, LeasingEnquiryStatusDTO dto) {

        LeasingEnquiryModel model = leasingEnquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leasing enquiry not found"));

        if (dto.getStatus() == null
                || !VALID_STATUSES.contains(dto.getStatus())) {
            throw new RuntimeException("Invalid enquiry status");
        }

        model.setStatus(dto.getStatus());

        if (dto.getInternalNotes() != null) {
            model.setInternalNotes(dto.getInternalNotes());
        }

        leasingEnquiryRepository.save(model);
    }

    private LeasingEnquiryListDTO constructResponse(LeasingEnquiryModel model) {

        LeasingEnquiryListDTO dto = new LeasingEnquiryListDTO();

        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setBrand(model.getBrand());
        dto.setEmail(model.getEmail());
        dto.setPhone(model.getPhone());
        dto.setCategory(model.getCategory());
        dto.setSize(model.getSize());
        dto.setNotes(model.getNotes());
        dto.setSubmittedAt(model.getSubmittedAt());
        dto.setStatus(model.getStatus());
        dto.setInternalNotes(model.getInternalNotes());

        return dto;
    }
}
