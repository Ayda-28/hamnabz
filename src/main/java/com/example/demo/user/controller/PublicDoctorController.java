package com.example.demo.user.controller;

import com.example.demo.user.dto.DoctorPublicView;
import com.example.demo.user.service.DoctorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** فهرست عمومی پزشکان تأییدشده؛ بدون نیاز به ورود. */
@RestController
@RequestMapping("/api/public/doctors")
public class PublicDoctorController {

    private final DoctorService doctorService;

    public PublicDoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @Operation(summary = "فهرست پزشکان تأییدشده", description = "فهرست عمومی پزشکان متخصص قلب و عروق با وضعیت تأییدشده را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping
    public List<DoctorPublicView> getApprovedDoctors() {
        return doctorService.getApprovedDoctors().stream().map(DoctorPublicView::from).toList();
    }
}