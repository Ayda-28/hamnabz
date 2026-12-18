package com.example.demo.user;

import jakarta.persistence.*;

@Entity
@Table(name = "specialties")
// Specialty: مسئولیت و نقش این جزء را در ساختار سامانه مشخص می‌کند.
public class Specialty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
// وابستگی‌ها و داده‌های این جزء باید با قرارداد لایه‌های مرتبط سازگار بمانند.
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 80)
// تغییر این بخش را با توجه به اثر آن بر سایر قابلیت‌ها انجام دهید.
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
