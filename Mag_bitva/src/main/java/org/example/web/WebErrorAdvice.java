package org.example.web;

import org.example.service.MissionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class WebErrorAdvice {

    @ExceptionHandler(MissionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(MissionNotFoundException exception, Model model) {
        model.addAttribute("title", "Миссия не найдена");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(IllegalArgumentException exception, Model model) {
        model.addAttribute("title", "Некорректный запрос");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }
}
