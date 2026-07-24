package com.example.SpringDataDemo.service;

import com.example.SpringDataDemo.dto.CreateUserDto;
import com.example.SpringDataDemo.dto.UserDto;
import com.example.SpringDataDemo.entities.User;
import com.example.SpringDataDemo.exception.UserNotFoundException;
import com.example.SpringDataDemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<UserDto> getUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        return map(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public List<UserDto> getUsersPaginated(int page, int pageSize, String direction, String sortBy) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, pageSize, sort);

        return userRepository.findAll(pageable)
                .stream()
                .map(this::map)
                .toList();
    }

    private User getLoggedInUser() {
        String email = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();

        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found"));
    }


    public UserDto getCurrentUser() {
        User user = getLoggedInUser();
        return map(user);
    }

    @Transactional
    public UserDto updateCurrentUser(CreateUserDto updateUserDto) {
        User user = getLoggedInUser();

        user.setName(updateUserDto.getName());
        user.setEmail(updateUserDto.getEmail());

        return map(user);
    }

    private UserDto map(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
