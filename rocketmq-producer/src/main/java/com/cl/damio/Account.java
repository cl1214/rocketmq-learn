package com.cl.damio;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.checkerframework.checker.units.qual.A;

@Data
@AllArgsConstructor
public class Account {

    private Integer userId;
    private String desc;
}
