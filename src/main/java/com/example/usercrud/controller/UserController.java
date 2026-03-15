package com.example.usercrud.controller;

import com.example.usercrud.model.User;
import com.example.usercrud.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // ===============================
    // REGISTER USER (NEW)
    // ===============================
  @PostMapping("/register")
public User registerUser(@RequestBody User user) {
    return service.registerUser(user);
}
    // ===============================
    // GET ALL USERS
    // ===============================
    @GetMapping
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    // ===============================
    // GET USER BY ID
    // ===============================
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return service.getUserById(id);
    }

    // ===============================
    // UPDATE USER
    // ===============================
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id,
                           @RequestBody User user) {
        return service.updateUser(id, user);
    }

    // ===============================
    // DELETE USER
    // ===============================
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return "User deleted successfully";
    }
}