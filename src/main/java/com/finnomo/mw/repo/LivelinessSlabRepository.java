package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.LivelinessSlab;
import com.finnomo.mw.model.LivelinessSlab.ModuleName;

@Repository
public interface LivelinessSlabRepository extends JpaRepository<LivelinessSlab, Long> {

	List<LivelinessSlab> findByModuleName(ModuleName moduleName);

}