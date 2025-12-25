package com.university.coursework.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.university.coursework.domain.UserDTO;
import com.university.coursework.domain.enums.Role;
import com.university.coursework.entity.UserEntity;
import com.university.coursework.exception.UserNotFoundException;
import com.university.coursework.repository.UserRepository;
import com.university.coursework.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    private UUID userId;
    private UserEntity userEntity;
    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordEncoder);
        userId = UUID.randomUUID();

        userEntity = UserEntity.builder()
                .id(userId)
                .email("test_user@example.com")
                .password("encodedPassword")
                .username("TestUser")
                .role(Role.USER)
                .build();

        userDTO = UserDTO.builder()
                .id(userId)
                .email("test_user@example.com")
                .username("TestUser")
                .build();
    }

    @Test
    void testFindAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(userEntity));

        List<UserDTO> result = userService.findAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TestUser", result.get(0).getUsername());
        verify(userRepository).findAll();
    }

    @Test
    void testFindUserById() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));

        UserDTO result = userService.findUserById(userId);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("test_user@example.com", result.getEmail());
        verify(userRepository).findById(userId);
    }

    @Test
    void testFindUserByIdNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserById(userId));
    }

    @Test
    void testCreateUser() {
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);

        UserDTO result = userService.createUser(userDTO, "strongpassword");

        assertNotNull(result);
        assertEquals("test_user@example.com", result.getEmail());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void testUpdateUser() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.encode(anyString())).thenReturn("newHashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.<UserEntity>getArgument(0));

        UserDTO updatedDTO = UserDTO.builder()
                .email("updated_user@example.com")
                .username("UpdatedUser")
                .build();

        UserDTO result = userService.updateUser(userId, updatedDTO, passwordEncoder.encode("newpassword"));

        assertNotNull(result);
        assertEquals("updated_user@example.com", result.getEmail());
        assertEquals("UpdatedUser", result.getUsername());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void testDeleteUser() {
        when(userRepository.existsById(userId)).thenReturn(true);
        userService.deleteUser(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void testDeleteUserNotFound() {
        when(userRepository.existsById(userId)).thenReturn(false);
        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(userId));
    }
}
