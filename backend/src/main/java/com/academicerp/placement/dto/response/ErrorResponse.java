
package com.academicerp.placement.dto.response;

import java.time.Instant;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private Instant timestamp;

    private int status;

    private String error;

    private String errorCode;

    private String message;

    private String path;

    private Map<String, String> fieldErrors;

}
