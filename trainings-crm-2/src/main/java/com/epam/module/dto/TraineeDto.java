package com.epam.module.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class TraineeDto extends UserDto {
    private Long id;

    @ToString.Exclude
    private LocalDate dateOfBirth;

    @ToString.Exclude
    private String address;

    private Set<Long> trainerIds;
}
