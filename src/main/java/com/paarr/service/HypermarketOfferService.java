
package com.paarr.service;

import java.util.List;

import com.paarr.dto.HypermarketOfferDTO;
import com.paarr.dto.HypermarketOfferResponseDTO;

public interface HypermarketOfferService {

    HypermarketOfferResponseDTO save(HypermarketOfferDTO dto);

    List<HypermarketOfferResponseDTO> list(boolean activeOnly);

    HypermarketOfferResponseDTO get(Long id);

    void delete(Long id);
}
