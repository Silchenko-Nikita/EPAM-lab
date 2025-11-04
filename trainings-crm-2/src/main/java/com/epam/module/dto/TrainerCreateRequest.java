package com.epam.module.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class TrainerCreateRequest extends UserCreateRequest {
    private String specialization;
}
