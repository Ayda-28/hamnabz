package com.example.demo.record.domain;

import com.example.demo.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "prescription_versions")
// PrescriptionVersion: وضعیت و داده‌های اصلی این موجودیت دامنه را نگه می‌دارد.
public class PrescriptionVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
// نگاشت فیلدها به ستون‌های پایگاه داده باید با migrationهای متناظر سازگار باشد.
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
// تغییر وضعیت موجودیت می‌تواند بر قواعد و ارتباط‌های سایر بخش‌ها اثر بگذارد.
    private Prescription prescription;

    @Column(name = "version_no", nullable = false)
    private Short versionNo;

    @Column(name = "prescription_text", nullable = false, columnDefinition = "TEXT")
    private String prescriptionText;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "edited_by", nullable = false)
    private User editedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
    }

    public Short getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(Short versionNo) {
        this.versionNo = versionNo;
    }

    public String getPrescriptionText() {
        return prescriptionText;
    }

    public void setPrescriptionText(String prescriptionText) {
        this.prescriptionText = prescriptionText;
    }

    public User getEditedBy() {
        return editedBy;
    }

    public void setEditedBy(User editedBy) {
        this.editedBy = editedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
