package com.backus.registro.infrastructure.rest.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({
            // Usamos un "negative lookahead" para excluir ws-alerts
            "/{path:(?!ws-alerts)[^\\.]*}",
            "/pc/**",
            "/tablet/**"
    })
    public String redirect() {
        return "forward:/index.html";
    }
}