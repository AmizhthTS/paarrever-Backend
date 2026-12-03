
package com.paarr.service;

import com.paarr.dto.LeasingEnquiryDTO;
import com.paarr.dto.LeasingEnquiryPageDTO;
import com.paarr.dto.LeasingEnquiryResponseDTO;
import com.paarr.dto.LeasingEnquiryStatusDTO;

public interface LeasingEnquiryService {

    LeasingEnquiryResponseDTO submit(LeasingEnquiryDTO dto);

    LeasingEnquiryPageDTO list(
            String status, String search, int page, int limit);

    void updateStatus(String id, LeasingEnquiryStatusDTO dto);
}
