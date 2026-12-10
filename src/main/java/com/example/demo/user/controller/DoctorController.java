package com.example.demo.user.controller;

import com.example.demo.user.dto.DoctorPublicView;
import com.example.demo.user.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorPublicView>> getApprovedDoctors(
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        // مرتب‌سازی بر اساس نام خانوادگی (طبق خواسته‌ی هم‌تیمی)
        Pageable pageable = PageRequest.of(page, size, Sort.by("user.lastName").ascending());

        Page<DoctorPublicView> result = doctorService.searchApproved(query, pageable)
                .map(DoctorPublicView::from);

        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }
}