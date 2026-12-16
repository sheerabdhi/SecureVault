package com.securevault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IntegrityController {

    @GetMapping("/integrity")
    public String integrity() {
        return "integrity";
    }
}
