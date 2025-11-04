package com.epam.service.impl.mapper;

import com.epam.module.dto.TraineeDto;
import com.epam.module.dto.TrainerDto;
import com.epam.module.dto.UserCreateResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserCreateResponseMapperTest {

    private final UserCreateResponseMapper mapper = Mappers.getMapper(UserCreateResponseMapper.class);

    @Test
    void toCreateResponse_fromTraineeDto_shouldMapUsernameAndPassword() {
        TraineeDto dto = new TraineeDto();
        dto.setUsername("trainee123");
        dto.setPassword("passTrainee");

        UserCreateResponse response = mapper.toCreateResponse(dto);

        assertNotNull(response);
        assertEquals("trainee123", response.getUsername());
        assertEquals("passTrainee", response.getPassword());
    }

    @Test
    void toCreateResponse_fromTrainerDto_shouldMapUsernameAndPassword() {
        TrainerDto dto = new TrainerDto();
        dto.setUsername("trainer456");
        dto.setPassword("passTrainer");

        UserCreateResponse response = mapper.toCreateResponse(dto);

        assertNotNull(response);
        assertEquals("trainer456", response.getUsername());
        assertEquals("passTrainer", response.getPassword());
    }
}
