package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.SampleQIDDetails;

@Repository
public interface SampleQIDDetailsRepository extends JpaRepository<SampleQIDDetails, Long> {
	public SampleQIDDetails findByQid(String qid);
}
