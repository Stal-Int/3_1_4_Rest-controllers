package com.example.restapp.service;


import com.example.restapp.model.Role;
import com.example.restapp.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Set;

public interface UserService extends UserDetailsService {
    List<User> getAllUsers();

    User getUser(Long id);

    User findByUsername(String username);

    void saveUser(User user);

    void deleteUser(Long id);

    void updateUser(User user);

    void saveUserWithRoles(User user, Set<Role> roles);

    Set<Role> mapRoleNames(String[] roleNames);
}
