package com.volunteer.controller;

import com.volunteer.common.Result;
import com.volunteer.dto.UserDTO;
import com.volunteer.entity.User;
import com.volunteer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    public Result<List<UserDTO>> getAllUsers() {
        List<User> users = userService.findAll();
        List<UserDTO> userDTOs = users.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(userDTOs);
    }
    
    @GetMapping("/{id}")
    public Result<UserDTO> getUserById(@PathVariable Long id) {
        return userService.findById(id)
                .map(user -> Result.success(toDTO(user)))
                .orElse(Result.error("用户不存在"));
    }
    
    @PostMapping
    public Result<UserDTO> createUser(@RequestBody User user) {
        try {
            User created = userService.createUser(user);
            return Result.success(toDTO(created));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<UserDTO> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updated = userService.updateUser(id, userDetails);
            return Result.success(toDTO(updated));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
    
    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setName(user.getName());
        dto.setStudentId(user.getStudentId());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole() != null ? user.getRole().name() : null);
        dto.setTotalPoints(user.getTotalPoints());
        dto.setTotalHours(user.getTotalHours());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
