package com.example.demo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Email ထပ်တာ၊ သုံးထားတဲ့ record ကိုဖျက်တာ စတဲ့ DB constraint အမှားများ
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        ModelAndView mav = new ModelAndView("error/4xx");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("status", 409);
        mav.addObject("error", "Conflict");
        mav.addObject("message", "This record already exists or is used by other data.");
        return mav;
    }
}