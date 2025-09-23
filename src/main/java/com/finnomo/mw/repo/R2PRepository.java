package com.finnomo.mw.repo;

import com.finnomo.mw.model.R2PPaymentLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface R2PRepository extends JpaRepository<R2PPaymentLink, Long> {

    List<R2PPaymentLink> findAll();

    R2PPaymentLink findByPaymentUniqueCodeAndIsActive(String paymentCode, boolean isActive);

    @Query("SELECT e FROM R2PPaymentLink e WHERE e.createdTime <= :createdTime")
    List<R2PPaymentLink> findByCreatedTime(@Param("createdTime") Date createdTime);


    @Query("SELECT e FROM R2PPaymentLink e " +
            "WHERE (e.requesteeId = :customerId OR e.requesterId = :customerId) " +
            "AND e.status <> 'EXPIRED' " +
            " AND e.createdTime >= :threshold " +
            " ORDER BY e.createdTime DESC")
    List<R2PPaymentLink> findActiveLinksByRequesteeAndRequesterId(@Param("customerId") Long customerId,
                                                                  @Param("threshold") Timestamp threshold);

    @Query("SELECT e FROM R2PPaymentLink e WHERE e.isActive = :isActive AND e.status != :status AND e.paymentUniqueCode = :paymentUniqueCode")
    Optional<R2PPaymentLink> findByIsActiveAndNotIsExpiredAndPaymentUniqueCode(@Param("isActive") Boolean isActive,
                                                                            @Param("status") String status,
                                                                            @Param("paymentUniqueCode") String paymentUniqueCode);

    @Query("SELECT e FROM R2PPaymentLink e WHERE e.status = :status " +
            " AND e.createdTime <= :threshold" +
            " AND (e.param2 IS NULL OR e.transactionStatus = 'FAILED')")
    List<R2PPaymentLink> findByStatusAndCreatedTimeBeforeAndParam2IsNull(@Param("status") R2PPaymentLink.Status status,
                                                          @Param("threshold") Timestamp threshold);


    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.isActive = :isActive WHERE e.id = :id")
    int updateIsActiveById(@Param("isActive") boolean isActive, @Param("id") Long id);

    // COALESCE(:txnId, e.param2) will update e.param2 with :txnId only if txnId is not null
    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.status = :paymentLinkStatus, " +
            "e.param2 = COALESCE(:txnId, e.param2), e.requesteeRemarks = :remarks, e.transactionStatus = :transactionStatus, " +
            "e.updateTimeStamp = :currentTimeStamp, " +
            "e.transactionStatusDateTime = :transactionStatusDateTime " +
            "WHERE e.paymentUniqueCode = :paymentUniqueCode")
    int updatePaymentLinkStatus(@Param("paymentLinkStatus") R2PPaymentLink.Status paymentLinkStatus,
                                @Param("paymentUniqueCode") String paymentUniqueCode,
                                @Param("remarks") String remarks,
                                @Param("txnId") String txnId,@Param("transactionStatus") String transactionStatus,
                                @Param("currentTimeStamp") Timestamp currentTimeStamp,
                                @Param("transactionStatusDateTime") Timestamp transactionStatusDateTime);

    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.transactionStatus = :transactionStatus, " +
            "e.transactionStatusDateTime = :transactionStatusDateTime, " +
            "e.status = :paymentLinkStatus " +
            "WHERE e.param2 = :txnId")
    int updateTransactionStatus(@Param("paymentLinkStatus") R2PPaymentLink.Status paymentLinkStatus,
                                @Param("txnId") String txnId,
                                @Param("transactionStatus") String transactionStatus,
                                @Param("transactionStatusDateTime") Timestamp transactionStatusDateTime);

    @Modifying
    @Transactional
    @Query("UPDATE R2PPaymentLink e SET e.param3 = :r2pPaymentLinkPayload " +
            "WHERE e.paymentUniqueCode = :paymentUniqueCode AND e.status = :paymentLinkStatus")
    int updatePaymentDataIntoParam3(@Param("paymentLinkStatus") R2PPaymentLink.Status paymentLinkStatus,
                                @Param("paymentUniqueCode") String paymentUniqueCode,
                                @Param("r2pPaymentLinkPayload") String r2pPaymentLinkPayload);


    @Query("Select e from R2PPaymentLink e Where " +
            " e.status = :paymentLinkStatus AND " +
            " e.paymentUniqueCode = :paymentUniqueCode")
    Optional<R2PPaymentLink> findFirstByPaymentUniqueCodeAndStatus(@Param("paymentLinkStatus") R2PPaymentLink.Status paymentLinkStatus,
                                                                   @Param("paymentUniqueCode") String paymentUniqueCode);

    @Query("SELECT e FROM R2PPaymentLink e WHERE e.requesterId = :customerId AND e.createdTime BETWEEN :startDate AND :endDate AND e.isActive = true")
    List<R2PPaymentLink> findActiveLinksByRequesterIdAndDateRange(
            @Param("customerId") Long customerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    @Query("SELECT e FROM R2PPaymentLink e " +
            "WHERE e.requesterId = :customerId " +
            "AND e.isActive = true " +
            "AND TRUNC(e.createdTime) = TRUNC(SYSDATE)")
    List<R2PPaymentLink> findActiveLinksTodayByRequesterId(@Param("customerId") Long customerId);


    Optional<R2PPaymentLink> findFirstByRequesteeIdAndStatusOrderByCreatedTimeDesc(Long requesteeId,
                                                                         R2PPaymentLink.Status status);


    @Query("SELECT e FROM R2PPaymentLink e WHERE e.param2 = :transactionID")
    Optional<R2PPaymentLink> findFistByParam2TransactionID(@Param("transactionID") String transactionID);


    @Query("SELECT e FROM R2PPaymentLink e WHERE e.id = :requestId")
    Optional<R2PPaymentLink> findFirstByRequestId(@Param("requestId") Long requestId);

}