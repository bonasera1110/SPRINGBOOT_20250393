package com.example.demo.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.service.TestService;

@Controller
public class DemoController {
    @Autowired
    TestService testService;

    @GetMapping("/hello")
    public String hello(Model model) { 
        model.addAttribute("data", " 반갑습니다.");
        return "hello"; 
    }
    

    @GetMapping("/hello2")
    public String hello2(Model model) {
        model.addAttribute("name", "홍길동");
        model.addAttribute("message", "두 번째 헬로 페이지입니다.");
        model.addAttribute("course", "Spring Boot");
        model.addAttribute("number", 2);
        model.addAttribute("today", java.time.LocalDate.now());
        return "hello2";
    }

    @GetMapping("/testdb")
    public String getAllTestDBs(Model model) {
    TestDB test = testService.findByName("홍길동");
    model.addAttribute("data4", test);
    System.out.println("데이터 출력 디버그 : " + test);
    return "testdb";
    }
}