package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.user.service.DoctorService;
import org.springframework.web.bind.annotation.*;
import com.example.demo.user.dto.DoctorPublicView;

import java.util.List;
@RestController
@RequestMapping("/api/public/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DoctorPublicView> getApprovedDoctors() {
        return doctorService.getApprovedDoctors().stream().map(DoctorPublicView::from).toList();
    }
}