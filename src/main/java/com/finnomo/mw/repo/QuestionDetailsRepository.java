package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.DelinkQuestionMaster;

@Repository
public interface QuestionDetailsRepository extends JpaRepository<DelinkQuestionMaster, Long> {

	List<DelinkQuestionMaster> findAllByIsEnabled(boolean b);

}