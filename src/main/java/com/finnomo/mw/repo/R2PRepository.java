package com.finnomo.mw.repo;

import com.finnomo.mw.model.R2PPaymentLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
public interface R2PRepository extends JpaRepository<R2PPaymentLink, Long> {

    List<R2PPaymentLink> findAll();

    R2PPaymentLink findByPaymentUniqueCodeAndIsActive(String paymentCode, boolean isActive);

    @Query("SELECT e FROM R2PPaymentLink e WHERE e.createdTime <= :createdTime")
    List<R2PPaymentLink> findByCreatedTime(@Param("createdTime") Date createdTime);

    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.isActive = :isActive WHERE e.id = :id")
    int updateIsActiveById(@Param("isActive") boolean isActive, @Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.status = :paymentLinkStatus WHERE " +
            "e.paymentUniqueCode = :paymentUniqueCode")
    int updatePaymentLinkStatus(@Param("paymentLinkStatus") String paymentLinkStatus,
                                @Param("paymentUniqueCode") String paymentUniqueCode);


}