package com.example.DesarrolloWeb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/modulos")
public class ModuloController {

    @GetMapping("/dashboard")
    public String dashboard() {
        return "modulos/dashboard-principal";
    }

    @GetMapping("/usuarios")
    public String usuarios() {
        return "modulos/gestion-usuarios";
    }

    @GetMapping("/perfiles")
    public String perfiles() {
        return "modulos/gestion-perfiles";
    }

    @GetMapping("/productos")
    public String productos() {
        return "modulos/gestion-productos";
    }

    @GetMapping("/categorias")
    public String categorias() {
        return "modulos/gestion-categorias";
    }


}