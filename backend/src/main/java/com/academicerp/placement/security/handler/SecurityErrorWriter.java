package com.academicerp.placement.security.handler;

import com.academicerp.placement.dto.response.ErrorResponse;
import com.academicerp.placement.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class SecurityErrorWriter {

    private final ObjectMapper objectMapper;

    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            ErrorCode errorCode,
            String message
    ) throws IOException {

        if (response.isCommitted()) {
            return;
        }

        HttpStatus httpStatus =
                HttpStatus.resolve(status);

        ErrorResponse error = ErrorResponse.builder()

                .timestamp(Instant.now())
                .status(status)

                .error(
                        httpStatus == null
                                ? "HTTP Error"
                                : httpStatus.getReasonPhrase()
                )

                .errorCode(errorCode.name())
                .message(message)
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        response.setStatus(status);

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding("UTF-8");

        response.setHeader(
                "Cache-Control",
                "no-store"
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                error
        );
    }
}