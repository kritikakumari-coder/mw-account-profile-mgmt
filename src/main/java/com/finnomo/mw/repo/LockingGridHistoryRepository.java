package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.LockGridHistory;

@Repository
public interface LockingGridHistoryRepository extends JpaRepository<LockGridHistory, Long> {

}