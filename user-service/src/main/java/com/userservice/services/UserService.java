package com.userservice.services;

import com.userservice.domain.User;

public interface UserService {

    User register(User user);

    User getUserById(Long id) throws Exception;
}
