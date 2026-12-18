package com.example.demo.record.domain;

import com.example.demo.user.domain.Patient;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "consents")
// Consent: وضعیت و داده‌های اصلی این موجودیت دامنه را نگه می‌دارد.
public class Consent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
// نگاشت فیلدها به ستون‌های پایگاه داده باید با migrationهای متناظر سازگار باشد.
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
// تغییر وضعیت موجودیت می‌تواند بر قواعد و ارتباط‌های سایر بخش‌ها اثر بگذارد.
    private Patient patient;

    @Column(name = "consent_version", nullable = false, length = 10)
    private String consentVersion;

    @CreationTimestamp
    @Column(name = "accepted_at", nullable = false, updatable = false)
    private LocalDateTime acceptedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public String getConsentVersion() {
        return consentVersion;
    }

    public void setConsentVersion(String consentVersion) {
        this.consentVersion = consentVersion;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }
}
