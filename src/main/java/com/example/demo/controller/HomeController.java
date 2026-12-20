package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.security.LandingPage;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        return "redirect:" + LandingPage.pathFor(authentication);
    }
}