package com.hm.auth_service.services;

import com.hm.auth_service.dtos.UserDto;
import com.hm.auth_service.entities.User;
import com.hm.auth_service.repositories.RoleRepository;
import com.hm.auth_service.repositories.UserRepository;
import com.hm.auth_service.security.JwtService;
import com.hm.auth_service.services.Impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private ModelMapper modelMapper;
    @Mock private RoleRepository roleRepository;
    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserServiceImpl service;

    @Test
    void createUserLeavesRolesEmptyAndDoesNotAssignDefaultRole() {
        UserDto dto = new UserDto();
        dto.setEmail("new@example.com");
        User user = new User();
        user.setEmail(dto.getEmail());
        User saved = new User();
        saved.setEmail(dto.getEmail());
        saved.setRoles(new java.util.HashSet<>());
        UserDto response = new UserDto();

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(modelMapper.map(dto, User.class)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(saved);
        when(modelMapper.map(saved, UserDto.class)).thenReturn(response);

        assertNotNull(service.createUser(dto));

        assertTrue(saved.getRoles().isEmpty());
        verify(roleRepository, never()).findByName(any());
        verify(userRepository).save(argThat(u -> u.getRoles().isEmpty()));
    }
}
