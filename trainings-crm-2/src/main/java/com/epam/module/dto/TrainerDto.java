package com.epam.module.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class TrainerDto extends UserDto {
    private Long id;
    private Long specialization;
    private Set<Long> traineeIds;
}
