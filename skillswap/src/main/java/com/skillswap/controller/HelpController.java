package com.skillswap.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HelpController {

    @GetMapping("/help")
    public String helpCenter(Model model) {
        model.addAttribute("pageTitle", "Help Center");
        return "help/help-center";
    }
}
