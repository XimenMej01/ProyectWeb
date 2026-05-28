package com.example.DesarrolloWeb.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/xixi")
public class xixicontroller {

    @GetMapping("/saludo")
    public String saludo(){
        return "Hola, soy Ximena y estoy probando";
    }
}
