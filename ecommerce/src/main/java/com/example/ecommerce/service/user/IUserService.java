package com.example.ecommerce.service.user;

import com.example.ecommerce.dto.UserDto;
import com.example.ecommerce.model.User;
import com.example.ecommerce.request.CreateUserRequest;
import com.example.ecommerce.request.UserUpdateRequest;

public interface IUserService {


    User getUserById(Long userId);
    User createUser(CreateUserRequest request);
    User updateUser(UserUpdateRequest request, Long userId);
    void deleteUser(Long userId);

    UserDto convertUserToDto(User user);
}
