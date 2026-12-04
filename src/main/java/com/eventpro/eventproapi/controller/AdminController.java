package com.eventpro.eventproapi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    @GetMapping("/dashbord")
    public ResponseEntity<?>getDashboard(){
        return ResponseEntity.ok(Map.of(
                "message","Bienvenue sur le tableau de bord administrateur EventPro"
        ));
    }
}
