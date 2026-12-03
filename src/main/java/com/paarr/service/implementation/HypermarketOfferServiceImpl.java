
package com.paarr.service.implementation;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.paarr.dto.HypermarketOfferDTO;
import com.paarr.dto.HypermarketOfferResponseDTO;
import com.paarr.entity.HypermarketOfferModel;
import com.paarr.repository.HypermarketOfferRepository;
import com.paarr.service.HypermarketOfferService;

@Service
public class HypermarketOfferServiceImpl implements HypermarketOfferService {

    @Autowired
    private HypermarketOfferRepository hypermarketOfferRepository;

    @Override
    public HypermarketOfferResponseDTO save(HypermarketOfferDTO dto) {

        HypermarketOfferModel model;

        if (dto.getId() != null && dto.getId() > 0) {
            model = hypermarketOfferRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Hypermarket offer not found"));
        } else {
            model = new HypermarketOfferModel();
            model.setActive(true);
        }

        model.setBadge(dto.getBadge());
        model.setTitle(dto.getTitle());
        model.setHighlight(dto.getHighlight());
        model.setDescription(dto.getDescription());
        model.setDisplayOrder(dto.getOrder());

        if (dto.getActive() != null) {
            model.setActive(dto.getActive());
        }

        model = hypermarketOfferRepository.save(model);

        return constructResponse(model);
    }

    @Override
    public List<HypermarketOfferResponseDTO> list(boolean activeOnly) {

        List<HypermarketOfferModel> offerList;

        if (activeOnly) {
            offerList = hypermarketOfferRepository.findByActiveTrueOrderByDisplayOrderAsc();
        } else {
            offerList = hypermarketOfferRepository.findAllByOrderByDisplayOrderAsc();
        }

        return offerList.stream()
                .map(this::constructResponse)
                .collect(Collectors.toList());
    }

    @Override
    public HypermarketOfferResponseDTO get(Long id) {

        HypermarketOfferModel model = hypermarketOfferRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Hypermarket offer not found");
        }

        return constructResponse(model);
    }

    @Override
    public void delete(Long id) {

        HypermarketOfferModel model = hypermarketOfferRepository.findByIdAndActiveTrue(id);

        if (model == null) {
            throw new RuntimeException("Hypermarket offer not found");
        }

        model.setActive(false);
        hypermarketOfferRepository.save(model);
    }
    

    private HypermarketOfferResponseDTO constructResponse(HypermarketOfferModel model) {

        HypermarketOfferResponseDTO dto = new HypermarketOfferResponseDTO();

        dto.setId(model.getId());
        dto.setBadge(model.getBadge());
        dto.setTitle(model.getTitle());
        dto.setHighlight(model.getHighlight());
        dto.setDescription(model.getDescription());
        dto.setActive(model.getActive());
        dto.setOrder(model.getDisplayOrder());

        return dto;
    }
}
