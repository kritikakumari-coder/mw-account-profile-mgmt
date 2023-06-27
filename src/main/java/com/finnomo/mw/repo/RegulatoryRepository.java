package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.RegulatoryRequest;

@Repository
public interface RegulatoryRepository extends JpaRepository<RegulatoryRequest, Long>, JpaSpecificationExecutor<RegulatoryRequest> {
}
