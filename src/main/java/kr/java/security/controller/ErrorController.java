package kr.java.security.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// #3
@Controller
@RequestMapping("/error")
public class ErrorController {

    @PostMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}
