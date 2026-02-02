package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.finnomo.mw.model.MerchantFunctionality;

@Repository
public interface MerchantFunctionalityRepository extends JpaRepository<MerchantFunctionality, Long> {

	List<MerchantFunctionality> findByOrgId(Long orgId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("delete from MerchantFunctionality m where m.orgId = :orgId")
    int deleteByOrgId(@Param("orgId") Long orgId);

    List<MerchantFunctionality> findByOrgIdAndFunctionalityIn(Long orgId, List<String> enabledFunctionalityList);

    List<MerchantFunctionality> findByOrgIdAndChannel(Long orgId, String channel);
}

