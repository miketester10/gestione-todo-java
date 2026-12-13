package com.example.dataware.todolist.filter;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.example.dataware.todolist.exception.ErrorResponse;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class FilterErrorResponseWriter {

    private final ObjectMapper objectMapper;

    /**
     * Scrive la risposta di errore JSON quando un filtro interrompe la richiesta
     * prima che raggiunga il controller.
     */
    public void sendError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        ErrorResponse errorResponse = ErrorResponse.of(status.value(), status.getReasonPhrase(), message);

        String errorResponseString = objectMapper.writeValueAsString(errorResponse);

        response.setContentType(MediaType.APPLICATION_JSON.toString());
        response.setStatus(status.value());
        response.getWriter().write(errorResponseString);
    }
}
