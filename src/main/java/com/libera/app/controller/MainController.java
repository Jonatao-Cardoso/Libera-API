package com.libera.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping({ "/login", "/admin/**", "/cliente/**" })
    public String index() {
        return "forward:/index.html"; // Garante que o Spring carregue index.html corretamente
    }
}
