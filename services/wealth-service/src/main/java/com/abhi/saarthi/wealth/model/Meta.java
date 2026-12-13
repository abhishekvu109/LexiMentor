package com.abhi.saarthi.wealth.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "build")
public class Meta {
    private String code;
    private String description;
    private int status;
}
