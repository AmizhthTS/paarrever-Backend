
package com.paarr.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paarr.entity.HypermarketOfferModel;

@Repository
public interface HypermarketOfferRepository extends JpaRepository<HypermarketOfferModel, Long> {

    List<HypermarketOfferModel> findByActiveTrueOrderByDisplayOrderAsc();

    List<HypermarketOfferModel> findAllByOrderByDisplayOrderAsc();

    HypermarketOfferModel findByIdAndActiveTrue(Long id);
}
