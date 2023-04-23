package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.RequestResponseLogger;

/**
 * 
 * @author biswa.sahoo
 *
 */
@Repository
public interface RequestResponseLoggerRepository extends JpaRepository<RequestResponseLogger, Long> {

}
