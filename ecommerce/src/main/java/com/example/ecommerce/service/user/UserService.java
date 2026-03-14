package com.example.ecommerce.service.user;

import com.example.ecommerce.dto.UserDto;
import com.example.ecommerce.exceptions.AlreadyExistsException;
import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.request.CreateUserRequest;
import com.example.ecommerce.request.UserUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService{

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
    }


    public User createUser(CreateUserRequest request) {

        // 1. Check if email already exists
        boolean exists = userRepository.existsByEmail(request.getEmail());

        if (exists) {
            throw new AlreadyExistsException("Oops! " + request.getEmail() + " already exists!");
        }

        // 2. Create new User object
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        // 3. Save user in database
        User savedUser = userRepository.save(user);

        // 4. Return saved user
        return savedUser;
    }

    @Override
    public User updateUser(UserUpdateRequest request, Long userId) {

        // 1. Find user by ID
        Optional<User> optionalUser = userRepository.findById(userId);

        // 2. Check if user exists
        if (!optionalUser.isPresent()) {
            throw new ResourceNotFoundException("User not found!");
        }

        // 3. Get the existing user
        User existingUser = optionalUser.get();

        // 4. Update fields
        existingUser.setFirstName(request.getFirstName());
        existingUser.setLastName(request.getLastName());

        // 5. Save updated user
        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.findById(userId).ifPresentOrElse(userRepository :: delete, () ->{
            throw new ResourceNotFoundException("User not found!");
        });
    }

    /*
    *
    * @Override
public void deleteUser(Long userId) {

    // 1. Find user by ID
    Optional<User> optionalUser = userRepository.findById(userId);

    // 2. Check if user exists
    if (optionalUser.isEmpty()) {
        throw new ResourceNotFoundException("User not found!");
    }

    // 3. Get the user
    User user = optionalUser.get();

    // 4. Delete the user
    userRepository.delete(user);
}
    * */

    @Override
    public UserDto convertUserToDto(User user) {
        return modelMapper.map(user, UserDto.class);
    }
}
