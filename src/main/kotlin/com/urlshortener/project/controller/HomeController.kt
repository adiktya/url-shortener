package com.urlshortener.project.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {

    /**
     * Redirect root path to index.html
     */
    @GetMapping("/")
    fun home(): String {
        return "forward:/index.html"
    }
}

