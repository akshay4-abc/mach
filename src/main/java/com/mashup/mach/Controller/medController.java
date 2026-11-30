package com.mashup.mach.Controller;

import com.mashup.mach.dto.SignUpRequest;
import com.mashup.mach.service.MedService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class medController {

    private final MedService medService;

    public medController(MedService medService) {
        this.medService = medService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/medicines";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signUpRequest", new SignUpRequest());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("signUpRequest") SignUpRequest request,
                         BindingResult result) {
        if (result.hasErrors()) {
            return "signup";   // show the page again with the error messages
        }
        try {
            medService.signup(request);
        } catch (ResponseStatusException ex) {
            result.rejectValue("email", "duplicate", ex.getReason());
            return "signup";
        }
        return "redirect:/login?registered";
    }
}