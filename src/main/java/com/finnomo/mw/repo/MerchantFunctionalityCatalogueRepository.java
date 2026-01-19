package com.finnomo.mw.repo;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.MerchantFunctionalityCatalogue;

@Repository
public interface MerchantFunctionalityCatalogueRepository extends JpaRepository<MerchantFunctionalityCatalogue, Long> {

	List<MerchantFunctionalityCatalogue> findByOrgTypeAndOrgSubType(String orgType, String orgSubType);

	List<MerchantFunctionalityCatalogue> findByOrgTypeAndOrgSubTypeAndFunctionalityIn(String orgType, String orgSubType, Collection<String> functionality);

    List<MerchantFunctionalityCatalogue> findAllByIsEnabledTrue();
}
