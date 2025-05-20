package com.userservice.services;

import com.userservice.domain.User;
import com.userservice.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private UserRepo userRepo;

    @Autowired
    UserServiceImpl(UserRepo userRepo) {
        this.userRepo = userRepo;
    }
    @Override
    public User register(User user) {
        return userRepo.save(user);
    }

    @Override
    public User getUserById(Long id) throws Exception {
        return userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
