package com.tutormatch.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TutorController {

    @GetMapping("/tutor_profile")
    public String tutorProfile() {
        return "tutor_profile";
    }

    @GetMapping("/tutor_dashboard")
    public String tutorDashboard() {
        return "tutor_dashboard";
    }
}