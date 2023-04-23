package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.RegulatoryRequestSteps;

/**
 * 
 * @author biswa.sahoo
 *
 */
@Repository
public interface RegulatoryRequestStepsRepository extends JpaRepository<RegulatoryRequestSteps, Long> {

}
