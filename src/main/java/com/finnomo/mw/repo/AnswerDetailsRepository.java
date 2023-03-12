package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.DelinkAnswer;

@Repository
public interface AnswerDetailsRepository extends JpaRepository<DelinkAnswer, Long>{

    List<DelinkAnswer> findAllByCustomerId(Long customerId);

}