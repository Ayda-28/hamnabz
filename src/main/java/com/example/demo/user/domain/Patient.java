package com.example.demo.user.domain;

import com.example.demo.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "patients")
// Patient: وضعیت و داده‌های اصلی این موجودیت دامنه را نگه می‌دارد.
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
// نگاشت فیلدها به ستون‌های پایگاه داده باید با migrationهای متناظر سازگار باشد.
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
// تغییر وضعیت موجودیت می‌تواند بر قواعد و ارتباط‌های سایر بخش‌ها اثر بگذارد.
    private User user;

    @Column(name = "national_code", nullable = false, length = 10, columnDefinition = "CHAR(10)")
    private String nationalCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getNationalCode() {
        return nationalCode;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }
}