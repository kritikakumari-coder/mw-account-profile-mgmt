package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.CustomerAgentCode;


public interface CustomerAgentCodeRepository extends JpaRepository<CustomerAgentCode, Long> {

	Page<CustomerAgentCode> findAll(Pageable pageable);

	List<CustomerAgentCode> findByOrderByAgentCode();

}
