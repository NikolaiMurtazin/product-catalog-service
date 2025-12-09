package ru.marketplace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.marketplace.dto.UserDto;
import ru.marketplace.mapper.UserMapper;
import ru.marketplace.model.Role;
import ru.marketplace.model.User;
import ru.marketplace.service.AuthService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserMapper userMapper;

    @Test
    @DisplayName("POST /auth/register - успешная регистрация")
    void register_ShouldReturnCreated() throws Exception {
        UserDto inputDto = new UserDto(null, "newuser", "pass", Role.USER);
        User userEntity = new User(null, "newuser", "pass", Role.USER);
        User savedUser = new User(1L, "newuser", "pass", Role.USER);
        UserDto resultDto = new UserDto(1L, "newuser", null, Role.USER);

        when(userMapper.toEntity(any(UserDto.class))).thenReturn(userEntity);
        when(authService.register(any(User.class))).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(resultDto);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("newuser"));
    }

    @Test
    @DisplayName("POST /auth/login - успешный вход")
    void login_Success_ShouldReturnOk() throws Exception {
        UserDto loginDto = new UserDto(null, "admin", "admin123", null);
        User user = new User(1L, "admin", "admin123", Role.ADMIN);
        UserDto resultDto = new UserDto(1L, "admin", null, Role.ADMIN);

        when(authService.login("admin", "admin123")).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(resultDto);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    @DisplayName("POST /auth/login - неверный пароль")
    void login_WrongPassword_ShouldReturnUnauthorized() throws Exception {
        UserDto loginDto = new UserDto(null, "admin", "wrong", null);
        when(authService.login("admin", "wrong")).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isUnauthorized());
    }
}