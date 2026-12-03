
package com.paarr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.paarr.entity.LeasingEnquiryModel;

@Repository
public interface LeasingEnquiryRepository extends
        JpaRepository<LeasingEnquiryModel, String>,
        JpaSpecificationExecutor<LeasingEnquiryModel> {
}
