package com.example.restapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin"; // Возвращает admin.html (вкладка админа)
    }

    @GetMapping("/user")
    public String userPage() {
        return "user"; // Возвращает user.html (вкладка простого юзера)
    }
}