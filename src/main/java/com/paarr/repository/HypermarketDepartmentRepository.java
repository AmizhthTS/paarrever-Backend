
package com.paarr.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paarr.entity.HypermarketDepartmentModel;

@Repository
public interface HypermarketDepartmentRepository
        extends JpaRepository<HypermarketDepartmentModel, Integer> {
	Page<HypermarketDepartmentModel> findByCategoryIdAndActiveTrue(
	        Long categoryId, Pageable pageable);

	Page<HypermarketDepartmentModel> findByCategoryId(
	        Long categoryId, Pageable pageable);

	Page<HypermarketDepartmentModel> findByActiveTrue(Pageable pageable);

	Page<HypermarketDepartmentModel> findAllBy(Pageable pageable);
    HypermarketDepartmentModel findByIdAndActiveTrue(Integer id);

    boolean existsByCategory(String category);
    
    long countByCategory(String category);
    List<HypermarketDepartmentModel>
    findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(Long categoryId);

    List<HypermarketDepartmentModel>
    findByCategoryIdOrderByDisplayOrderAsc(Long categoryId);

    long countByCategoryId(Long categoryId);
    long countByCategoryIdAndActiveTrue(Long categoryId);
}
