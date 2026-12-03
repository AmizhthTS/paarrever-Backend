
package com.paarr.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paarr.entity.HypermarketCategoryModel;

public interface HypermarketCategoryRepository
        extends JpaRepository<HypermarketCategoryModel, Long> {

    List<HypermarketCategoryModel> findByActiveTrueOrderByDisplayOrderAsc();

    List<HypermarketCategoryModel> findAllByOrderByDisplayOrderAsc();

    Optional<HypermarketCategoryModel> findByCategoryCodeIgnoreCase(
            String categoryCode);

    boolean existsByCategoryCodeIgnoreCase(String categoryCode);
}
