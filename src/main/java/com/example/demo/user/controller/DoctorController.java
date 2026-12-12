package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorPublicView;
import com.example.demo.user.dto.SecretaryCreateRequest;
import com.example.demo.user.dto.SecretaryView;
import com.example.demo.user.service.DoctorService;
import com.example.demo.user.service.SecretaryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api")
public class DoctorController {

    private final DoctorService doctorService;
    private final SecretaryService secretaryService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorController(DoctorService doctorService, SecretaryService secretaryService, CurrentUserProvider currentUserProvider) {
        this.doctorService = doctorService;
        this.secretaryService = secretaryService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/public/doctors")   // قبلاً: @GetMapping
    public List<DoctorPublicView> getApprovedDoctors() {
        return doctorService.getApprovedDoctors().stream().map(DoctorPublicView::from).toList();
    }
}