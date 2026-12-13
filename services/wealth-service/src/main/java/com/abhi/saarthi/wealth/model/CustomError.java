package com.abhi.saarthi.wealth.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(staticName = "build")
public class CustomError {
    private String field;
    private String description;
    private String code;
}
