package com.finnomo.mw.repo;

import javax.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.MWAgentAccessRights;

@Repository
public interface MWAgentAccessRightsRepository extends JpaRepository<MWAgentAccessRights, Long> {

	MWAgentAccessRights findByUserIdAndModuleIgnoreCase(@NotNull String agentId, String changeAccountStatus);

}