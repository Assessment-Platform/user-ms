package com.assessment.user.response;

import com.assessment.user.enumaration.ResponseStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommonResponse {

    private ResponseStatus status;
    private String message;
    private Object data;
    private int statusCode;
}