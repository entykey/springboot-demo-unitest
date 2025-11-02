package com.example.demo;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceMockTests {

    @Mock
    private UserRepository mockRepo;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        // Mockito will inject mockRepo into userService automatically
    }

    @Test
    void testAddUser() {
        User alice = new User(1L, "Alice");
        when(mockRepo.save(any(User.class))).thenReturn(alice);

        User result = userService.addUser(alice);

        assertEquals("Alice", result.getName());
        verify(mockRepo, times(1)).save(alice);
    }

    @Test
    void testGetUserFound() {
        when(mockRepo.findById(1L)).thenReturn(Optional.of(new User(1L, "Bob")));

        User user = userService.getUser(1L);

        assertNotNull(user);
        assertEquals("Bob", user.getName());
    }

    @Test
    void testGetUserNotFound() {
        when(mockRepo.findById(99L)).thenReturn(Optional.empty());

        User user = userService.getUser(99L);

        assertNull(user);
        verify(mockRepo, times(1)).findById(99L);
    }

    @Test
    void testGetAllUsers() {
        when(mockRepo.findAll()).thenReturn(List.of(
                new User(1L, "Alice"),
                new User(2L, "Bob")
        ));

        List<User> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertEquals("Bob", users.get(1).getName());
    }
}
