package com.epam.service.profile.impl;

import com.epam.module.dto.UserDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.User;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CredentialsProviderImplTest {

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CredentialsProviderImpl credentialsProvider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProvideUsernameAndPasswordToUser_generatesCorrectValues() {
        User user = new User();
        UserDto dto = new UserDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");

        when(usernameGenerator.generateUsername("John", "Doe", Set.of())).thenReturn("John.Doe");
        when(passwordGenerator.generatePassword(10)).thenReturn("0123456789");
        when(passwordEncoder.encode("0123456789")).thenReturn("encoded 0123456789");

        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        credentialsProvider.provideUsernameAndPasswordToUser(user, dto);

        assertEquals("John.Doe", user.getUsername());
        assertEquals("encoded 0123456789", user.getPassword());
    }

    @Test
    void testProvideUsernameToUser_skipsConflictingUsernamesWithTrainer() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Smith");

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("Bob.Jones");
        trainerUser.setFirstName("Bob");
        trainerUser.setLastName("Jones");
        trainer.setUser(trainerUser);

        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(trainerPage);
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        when(usernameGenerator.generateUsername("Anna", "Smith", Set.of("Bob.Jones")))
                .thenReturn("Anna.Smith");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("Anna.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_IdenticalUsernamesWithTrainer() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Smith");

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("Anna.Smith");
        trainerUser.setFirstName("Anna");
        trainerUser.setLastName("Smith");
        trainer.setUser(trainerUser);

        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(trainerPage);
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        credentialsProvider.provideUsernameToUser(user, dto);

        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), anySet());

        assertEquals("Anna.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_DifferentFirstNamesWithTrainer() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("John");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("John");
        dto.setLastName("Smith");

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("Anna.Smith");
        trainerUser.setFirstName("Anna");
        trainerUser.setLastName("Smith");
        trainer.setUser(trainerUser);

        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(trainerPage);
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        when(usernameGenerator.generateUsername("John", "Smith", Set.of("Anna.Smith")))
                .thenReturn("John.Smith");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("John.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_DifferentLastNamesWithTrainer() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Doe");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Doe");

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("Anna.Smith");
        trainerUser.setFirstName("Anna");
        trainerUser.setLastName("Smith");
        trainer.setUser(trainerUser);

        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(trainerPage);
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        when(usernameGenerator.generateUsername("Anna", "Doe", Set.of("Anna.Smith")))
                .thenReturn("Anna.Doe");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("Anna.Doe", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_skipsConflictingUsernamesWithTrainee() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Smith");

        Trainee trainee = new Trainee();
        User traineeUser = new User();
        traineeUser.setUsername("Bob.Jones");
        traineeUser.setFirstName("Bob");
        traineeUser.setLastName("Jones");
        trainee.setUser(traineeUser);

        Page<Trainee> traineePage = new PageImpl<>(List.of(trainee));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(traineePage);

        when(usernameGenerator.generateUsername("Anna", "Smith", Set.of("Bob.Jones")))
                .thenReturn("Anna.Smith");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("Anna.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_IdenticalUsernamesWithTrainee() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Smith");

        Trainee trainee = new Trainee();
        User traineeUser = new User();
        traineeUser.setUsername("Anna.Smith");
        traineeUser.setFirstName("Anna");
        traineeUser.setLastName("Smith");
        trainee.setUser(traineeUser);

        Page<Trainee> traineePage = new PageImpl<>(List.of(trainee));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(traineePage);

        credentialsProvider.provideUsernameToUser(user, dto);

        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), anySet());

        assertEquals("Anna.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_DifferentFirstNameWithTrainee() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("John");
        user.setLastName("Smith");

        UserDto dto = new UserDto();
        dto.setFirstName("John");
        dto.setLastName("Smith");

        Trainee trainee = new Trainee();
        User traineeUser = new User();
        traineeUser.setUsername("Anna.Smith");
        traineeUser.setFirstName("Anna");
        traineeUser.setLastName("Smith");
        trainee.setUser(traineeUser);

        Page<Trainee> traineePage = new PageImpl<>(List.of(trainee));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(traineePage);

        when(usernameGenerator.generateUsername("John", "Smith", Set.of("Anna.Smith")))
                .thenReturn("John.Smith");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("John.Smith", user.getUsername());
    }

    @Test
    void testProvideUsernameToUser_DifferentLastNamesWithTrainee() {
        User user = new User();
        user.setUsername("Anna.Smith");
        user.setFirstName("Anna");
        user.setLastName("Doe");

        UserDto dto = new UserDto();
        dto.setFirstName("Anna");
        dto.setLastName("Doe");

        Trainee trainee = new Trainee();
        User traineeUser = new User();
        traineeUser.setUsername("Anna.Smith");
        traineeUser.setFirstName("Anna");
        traineeUser.setLastName("Smith");
        trainee.setUser(traineeUser);

        Page<Trainee> traineePage = new PageImpl<>(List.of(trainee));
        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(traineePage);

        when(usernameGenerator.generateUsername("Anna", "Doe", Set.of("Anna.Smith")))
                .thenReturn("Anna.Doe");

        credentialsProvider.provideUsernameToUser(user, dto);

        assertEquals("Anna.Doe", user.getUsername());
    }

    @Test
    void testProvideUsernameAndPasswordToUser_withNullGenerators_doesNothing() {
        User user = new User();
        UserDto dto = new UserDto();

        credentialsProvider = new CredentialsProviderImpl(null, null, traineeRepository, trainerRepository, passwordEncoder);

        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        credentialsProvider.provideUsernameAndPasswordToUser(user, dto);

        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), anySet());
        verify(passwordGenerator, never()).generatePassword(anyInt());
    }

    @Test
    void testProvideUsernameToUser_withNullGenerators_doesNothing() {
        User user = new User();
        UserDto dto = new UserDto();

        credentialsProvider = new CredentialsProviderImpl(null, null, traineeRepository, trainerRepository, passwordEncoder);

        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());
        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(Page.empty());

        credentialsProvider.provideUsernameToUser(user, dto);

        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), anySet());
    }
}
