package com.homestay.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Hidden
public class TestController {
    @GetMapping("/")
    public String home() {
        return "forward:/home/index.html";
    }
}