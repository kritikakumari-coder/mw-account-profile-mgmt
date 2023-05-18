package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;

public interface AgentCodeConfigRepository extends JpaRepository<AgentCodeConfig, Long> {

	AgentCodeConfig findByAgentCode(String agentCode);

	Page<AgentCodeConfig> findAllByAgentType(AgentType agentType, Pageable pageable);

	List<AgentCodeConfig> findByAgentTypeOrderByAgentCode(AgentType agentType);

	AgentCodeConfig findByAgentCodeIgnoreCaseAndAgentType(String agentCode, AgentType agentType);
	
	List<AgentCodeConfig> findByAgentType(AgentType agentType);

}
