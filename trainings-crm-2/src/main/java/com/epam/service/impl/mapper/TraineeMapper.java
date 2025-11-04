package com.epam.service.impl.mapper;

import com.epam.module.dto.TraineeDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface TraineeMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.firstName", target = "firstName")
    @Mapping(source = "user.lastName", target = "lastName")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.password", target = "password")
    @Mapping(source = "user.active", target = "active")
    @Mapping(source = "trainers", target = "trainerIds", qualifiedByName = "mapTrainerIds")
    TraineeDto toDto(Trainee trainee);

    @Mapping(source = "trainerIds", target = "trainers", qualifiedByName = "mapToTrainers")
    @Mapping(target = "user", source = ".", qualifiedByName = "mapToUser")
    Trainee toEntity(TraineeDto dto);

    @Named("mapTrainerIds")
    default Set<Long> mapTrainerIds(Set<Trainer> trainers) {
        if (trainers == null) { return null; }
        return trainers.stream()
                .map(Trainer::getId)
                .collect(Collectors.toSet());
    }

    @Named("mapToTrainers")
    default Set<Trainer> mapToTrainers(Set<Long> trainerIds) {
        if (trainerIds == null) { return null; }
        return trainerIds.stream()
                .map(id -> {
                    Trainer t = new Trainer();
                    t.setId(id);
                    return t;
                })
                .collect(Collectors.toSet());
    }

    @Named("mapToUser")
    default User mapToUser(TraineeDto dto) {
        if (dto == null) { return null; }

        User user = new User();
        user.setId(dto.getUserId());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setActive(dto.isActive());
        return user;
    }
}
