package com.example.p2proyectolibre.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ModelAndView manejarNoEncontrado(RecursoNoEncontradoException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("mensaje", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView manejarIntegridadReferencial(DataIntegrityViolationException ex) {
        ModelAndView mav = new ModelAndView("error/integridad");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("mensaje",
                "No se puede completar la operación porque existen registros relacionados "
                        + "en la base de datos o el valor ya está registrado.");
        mav.addObject("detalleTecnico", ex.getMostSpecificCause().getMessage());
        return mav;
    }
}
