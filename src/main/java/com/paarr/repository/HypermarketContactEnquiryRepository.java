package com.paarr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.paarr.entity.HypermarketContactEnquiryModel;

public interface HypermarketContactEnquiryRepository extends JpaRepository<HypermarketContactEnquiryModel, String>, JpaSpecificationExecutor<HypermarketContactEnquiryModel> { }
