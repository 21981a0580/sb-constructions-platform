package com.sbconstructions.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    @GetMapping(value = {
            "/about", "/services", "/services/{slug}", "/projects", "/projects/{id}",
            "/gallery", "/team", "/testimonials", "/contact", "/faq", "/privacy", "/terms",
            "/login", "/register", "/forgot-password",
            "/customer", "/customer/{page}",
            "/admin", "/admin/{page}", "/admin/setup"
    })
    public String forwardToSpa() {
        return "forward:/index.html";
    }
}
