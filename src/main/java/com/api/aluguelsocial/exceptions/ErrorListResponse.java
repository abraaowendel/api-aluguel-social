package com.api.aluguelsocial.exceptions;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorListResponse {
    private HttpStatus status;
    private String message;
    private Instant timestamp;
    private List<ErrorDetails> errors = new ArrayList<>();
}