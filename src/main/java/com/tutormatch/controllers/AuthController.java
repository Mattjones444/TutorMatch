package com.tutormatch.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Model model) {

        model.addAttribute("showLogin", true);

        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpServletRequest request) {

        if (request.isUserInRole("TUTOR")) {
            return "redirect:/tutor_dashboard";
        }

        return "redirect:/";
    }
}

