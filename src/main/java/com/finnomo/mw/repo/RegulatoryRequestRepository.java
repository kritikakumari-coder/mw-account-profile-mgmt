package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.dto.RegulatoryRequestDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.model.RegulatoryRequest;

@Repository
public interface RegulatoryRequestRepository extends JpaRepository<RegulatoryRequest, Long> {

	RegulatoryRequest findFirstByCustomerIdAndAction(Long customerId, ActionType registration);

	List<RegulatoryRequestDTO> findAllByRfiFlag(Boolean rfiFlag);

}
