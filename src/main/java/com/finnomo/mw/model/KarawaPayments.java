package com.finnomo.mw.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;

@Entity
@Table(name = "mw_karawa_payments")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class KarawaPayments implements Serializable {

    private static final long serialVersionUID = -6799391340018357848L;

    public enum TripType {
        KERB, BOOKING;
    }

    @Id
    @Column(name = "karawa_qr_code_id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "karawa_qr_code_id_sequence")
    @SequenceGenerator(name = "karawa_qr_code_id_sequence", sequenceName = "KARAWA_QR_CODE_ID_SEQ")
    private Long karawaQRCodeId;

    @Column(name = "data")
    private String data;

    @Enumerated(EnumType.STRING)
    @Column(name = "trip_type")
    private TripType tripType;

    @Column(name = "fare")
    private Double fare;

    @Column(name = "trip_id", nullable = false)
    private String tripId;

    @CreationTimestamp
    @Column(name = "created_date_time")
    private Timestamp createdDateTime;

    @UpdateTimestamp
    @Column(name = "updated_date_time")
    private Timestamp updatedDateTime;
}
