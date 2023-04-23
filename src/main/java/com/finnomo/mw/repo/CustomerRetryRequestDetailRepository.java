package com.finnomo.mw.repo;

import java.sql.Timestamp;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.CustomerRetryRequestDetail;
import com.finnomo.mw.model.CustomerRetryRequestDetail.Type;

/**
 * @author sagar.kalra
 */
public interface CustomerRetryRequestDetailRepository extends JpaRepository<CustomerRetryRequestDetail, Long> {

	CustomerRetryRequestDetail findByCustomerId(Long customerId);

	CustomerRetryRequestDetail findByCustomerIdAndCreatedOnGreaterThanEqualAndType(Long customerId, Timestamp startDate,
			Type type);

}
