package com.vti.testing_system.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController// đánh đấu đây là class controller
public class HelloController {

    @GetMapping("hello")//GET
    public String hello() {
        return "Hello world!";
    }
}
