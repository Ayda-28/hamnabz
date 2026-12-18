package com.example.demo.user.controller;

import com.example.demo.user.domain.Doctor;
import com.example.demo.user.dto.DoctorPublicView;
import com.example.demo.user.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * فهرست عمومی پزشکان تأییدشده؛ بدون نیاز به ورود.
 * پارامترها: query (نام یا نام خانوادگی)، city، page (از ۰) و size (پیش‌فرض ۲۰، حداکثر ۱۰۰).
 * تعداد کل نتایج در هدر X-Total-Count برمی‌گردد.
 */
@RestController
@RequestMapping("/api/public/doctors")
public class PublicDoctorController {

    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private final DoctorService doctorService;

    public PublicDoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorPublicView>> getApprovedDoctors(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by("user.lastName", "user.firstName"));

        String cleanQuery = query.trim().replaceAll("\\s+", " ");
        Page<Doctor> result = doctorService.searchApproved(cleanQuery, city.trim(), pageable);
        List<DoctorPublicView> body = result.getContent().stream()
                .map(DoctorPublicView::from)
                .toList();

        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(body);
    }
}