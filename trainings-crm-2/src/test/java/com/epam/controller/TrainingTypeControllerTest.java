package com.epam.controller;

import com.epam.module.dto.TrainingTypeDto;
import com.epam.service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingTypeControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private TrainingTypeController trainingTypeController;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(trainingTypeController).build();
    }

    @Test
    void testGetAll_shouldReturnTrainingTypes() throws Exception {
        TrainingTypeDto type1 = new TrainingTypeDto();
        type1.setId(1L);
        type1.setName("Cardio");

        TrainingTypeDto type2 = new TrainingTypeDto();
        type2.setId(2L);
        type2.setName("Strength");

        List<TrainingTypeDto> trainingTypes = List.of(type1, type2);
        Page<TrainingTypeDto> page = new PageImpl<>(trainingTypes);

        Mockito.when(trainingTypeService.findAll(Pageable.unpaged())).thenReturn(page);

        mockMvc.perform(get("/api/v1/training-type/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Training types collected"))
                .andExpect(jsonPath("$.details.data[0].name").value("Cardio"))
                .andExpect(jsonPath("$.details.data[1].name").value("Strength"));
    }
}
