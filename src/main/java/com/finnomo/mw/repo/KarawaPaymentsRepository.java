package com.finnomo.mw.repo;

import com.finnomo.mw.model.KarawaPayments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KarawaPaymentsRepository extends JpaRepository<KarawaPayments, Long> {
}
