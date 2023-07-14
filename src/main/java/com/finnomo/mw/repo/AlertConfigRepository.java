/**
 * 
 */
package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.AlertConfig;

/**
 * @author shiv1.pandey
 *
 */
public interface AlertConfigRepository extends JpaRepository<AlertConfig, Long> {

	AlertConfig findByWalletId(Long customerWalletId);

}
