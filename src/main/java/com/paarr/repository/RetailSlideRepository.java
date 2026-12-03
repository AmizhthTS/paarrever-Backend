
package com.paarr.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paarr.entity.RetailSlideModel;

@Repository
public interface RetailSlideRepository extends JpaRepository<RetailSlideModel, Long> {

    List<RetailSlideModel> findByActiveTrueOrderByDisplayOrderAsc();

    List<RetailSlideModel> findAllByOrderByDisplayOrderAsc();

    RetailSlideModel findByIdAndActiveTrue(Long id);
}
