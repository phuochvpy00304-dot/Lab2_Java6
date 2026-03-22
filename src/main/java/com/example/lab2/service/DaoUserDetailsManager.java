package com.example.lab2.service;

import com.example.lab2.dao.UserDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class DaoUserDetailsManager implements UserDetailsService {

    @Autowired
    private UserDAO dao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.example.lab2.entity.User user = dao.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user: " + username));

        String password = user.getPassword();
        String[] roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getId().substring(5))
                .toArray(String[]::new);

        return User.withUsername(username).password(password).roles(roles).build();
    }
}
