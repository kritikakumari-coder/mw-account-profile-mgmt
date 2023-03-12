package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.AgentCodeConfig;

@Repository
public interface AgentCodeConfigRepository extends JpaRepository<AgentCodeConfig, Long> {

	AgentCodeConfig findByAgentCode(String agentCode);

}
