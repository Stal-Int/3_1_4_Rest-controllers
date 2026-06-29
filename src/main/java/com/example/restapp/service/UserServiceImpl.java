package com.example.restapp.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.restapp.model.Role;
import com.example.restapp.model.User;
import com.example.restapp.repository.RoleRepository;
import com.example.restapp.repository.UserRepository;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public void saveUser(User user) {
        Set<Role> managedRoles = new HashSet<>();

        // Если роли переданы с фронтенда, привязываем их к реальным сущностям из БД
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            for (Role role : user.getRoles()) {
                Role dbRole = roleRepository.findByName(role.getName());
                if (dbRole != null) {
                    managedRoles.add(dbRole);
                }
            }
        }

        // Если ролей нет, ставим по умолчанию ROLE_USER
        if (managedRoles.isEmpty()) {
            Role userRole = roleRepository.findByName("ROLE_USER");
            if (userRole != null) {
                managedRoles.add(userRole);
            }
        }

        user.setRoles(managedRoles);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        User existing = userRepository.findById(user.getId()).orElseThrow();

        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setAge(user.getAge());
        existing.setUsername(user.getUsername());

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // ИСПРАВЛЕНО: Привязываем роли из JSON к реальным сущностям БД по их именам
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Set<Role> managedRoles = new HashSet<>();
            for (Role role : user.getRoles()) {
                Role dbRole = roleRepository.findByName(role.getName());
                if (dbRole != null) {
                    managedRoles.add(dbRole);
                }
            }
            existing.setRoles(managedRoles);
        }

        userRepository.save(existing);
    }

    @Override
    @Transactional
    public void saveUserWithRoles(User user, Set<Role> roles) {
        user.setRoles(roles);
        saveUser(user);
    }

    @Override
    public Set<Role> mapRoleNames(String[] roleNames) {
        Set<Role> roles = new HashSet<>();
        for (String r : roleNames) {
            Role role = roleRepository.findByName("ROLE_" + r);
            if (role != null) {
                roles.add(role);
            }
        }

        return roles;
    }
}
