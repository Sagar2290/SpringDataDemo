package com.example.SpringDataDemo.controller;

import com.example.SpringDataDemo.dto.CreateUserDto;
import com.example.SpringDataDemo.dto.UserDto;
import com.example.SpringDataDemo.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMe(@Valid @RequestBody CreateUserDto updateUserDto) {
        return ResponseEntity.ok(userService.updateCurrentUser(updateUserDto));
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }

    @GetMapping("/paginated")
    public ResponseEntity<List<UserDto>> getUsersPaginated(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "name") String sortBy
    ) {
        return ResponseEntity.ok(userService.getUsersPaginated(page, pageSize, direction, sortBy));
    }


    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
 