package com.example.demo.user.dto;

import com.example.demo.user.domain.Doctor;

// DoctorPublicView: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record DoctorPublicView(Long id, String firstName, String lastName, String specialty,
                               String clinicName, String clinicAddress, String city,
                               Short experienceYears, String education, String medicalLicenseNo) {
    public static DoctorPublicView from(Doctor d) {
        return new DoctorPublicView(d.getId(), d.getUser().getFirstName(), d.getUser().getLastName(),
                d.getSpecialty(), d.getClinicName(), d.getClinicAddress(), d.getCity(),
                d.getExperienceYears(), d.getEducation(), d.getMedicalLicenseNo());
    }
}