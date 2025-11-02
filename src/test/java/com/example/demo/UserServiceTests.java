package com.example.demo;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTests {
    private UserService service;
    private UserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new UserRepository();
        service = new UserService(repository);
    }

    @Test
    void testAddAndGetUser() {
        service.addUser(new User(1L, "Alice"));
        User user = service.getUser(1L);
        assertEquals("Alice", user.getName());
    }

    @Test
    void testGetAllUsers() {
        service.addUser(new User(1L, "A"));
        service.addUser(new User(2L, "B"));
        List<User> all = service.getAllUsers();
        assertEquals(2, all.size());
    }

    @Test
    void testDeleteUser() {
        service.addUser(new User(1L, "X"));
        service.deleteUser(1L);
        assertNull(service.getUser(1L));
    }
}
