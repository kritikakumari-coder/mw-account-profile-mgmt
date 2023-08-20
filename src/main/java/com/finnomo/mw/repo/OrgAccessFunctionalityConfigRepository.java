/**
 * 
 */
package com.finnomo.mw.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.model.OrgAccessFunctionalityConfig;

/**
 * @author shiv1.pandey
 *
 */
@Repository
public interface OrgAccessFunctionalityConfigRepository extends JpaRepository<OrgAccessFunctionalityConfig, Long> {

	Optional<OrgAccessFunctionalityConfig> findFirstByOrganizationCodeAndIsActive(Long organizationCode,
			Boolean isActive);

	Optional<OrgAccessFunctionalityConfig> findFirstByOrganizationCodeAndTicketStatus(Long organizationCode,
			TicketStatus ticketStatus);

	List<OrgAccessFunctionalityConfig> findAllByOrganizationCodeAndIsActive(Long organizationCode, Boolean isActive);

	Optional<OrgAccessFunctionalityConfig> findFirstByOrganizationCodeAndTicketId(Long orgCode, Long ticketId);

	Optional<OrgAccessFunctionalityConfig> findFirstByOrganizationCodeAndIsActiveAndTicketStatus(Long customerId,
			boolean isActive, TicketStatus ticketStatus);
}
