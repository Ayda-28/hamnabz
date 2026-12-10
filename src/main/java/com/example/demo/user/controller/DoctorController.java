package com.example.demo.user.controller;

/*
 *
 * @author Parand
 */
import com.example.demo.user.service.DoctorService;
import org.springframework.web.bind.annotation.*;
import com.example.demo.user.dto.DoctorPublicView;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
@RestController
@RequestMapping("/api/public/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @Operation(summary = "فهرست پزشکان تأییدشده", description = "فهرست عمومی پزشکان متخصص قلب و عروق با وضعیت تأییدشده را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping
    public List<DoctorPublicView> getApprovedDoctors() {
        return doctorService.getApprovedDoctors().stream().map(DoctorPublicView::from).toList();
    }
}