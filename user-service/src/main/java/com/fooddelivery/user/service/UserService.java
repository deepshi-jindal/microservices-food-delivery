package com.fooddelivery.user.service;

import com.fooddelivery.common.exception.BadRequestException;
import com.fooddelivery.common.exception.ResourceNotFoundException;
import com.fooddelivery.user.dto.AuthResponse;
import com.fooddelivery.user.dto.LoginRequest;
import com.fooddelivery.user.dto.RegisterRequest;
import com.fooddelivery.user.dto.UpdateUserRequest;
import com.fooddelivery.user.dto.UserAddressDTO;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.entity.UserAddress;
import com.fooddelivery.user.entity.UserProfile;
import com.fooddelivery.user.repository.UserAddressRepository;
import com.fooddelivery.user.repository.UserProfileRepository;
import com.fooddelivery.user.repository.UserRepository;
import com.fooddelivery.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserAddressRepository userAddressRepository;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException("Phone number already exists");
        }

        // Create user
        User user = User.builder()
                .email(request.getEmail())
                .password(request.getPassword()) // In production, hash the password
                .phone(request.getPhone())
                .role(request.getRole())
                .status("ACTIVE")
                .build();

        user = userRepository.save(user);

        // Create user profile
        UserProfile profile = UserProfile.builder()
                .user(user)
                .name(request.getName())
                .build();

        userProfileRepository.save(profile);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .name(request.getName())
                .role(user.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // In production, verify hashed password
        if (!user.getPassword().equals(request.getPassword())) {
            throw new BadRequestException("Invalid credentials");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BadRequestException("User account is not active");
        }

        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElse(null);

        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .name(profile != null ? profile.getName() : null)
                .role(user.getRole())
                .build();
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public UserAddressDTO addAddress(Long userId, UserAddressDTO addressDTO) {
        User user = getUserById(userId);

        UserAddress address = UserAddress.builder()
                .user(user)
                .label(addressDTO.getLabel())
                .addressLine(addressDTO.getAddressLine())
                .city(addressDTO.getCity())
                .state(addressDTO.getState())
                .pincode(addressDTO.getPincode())
                .latitude(addressDTO.getLatitude())
                .longitude(addressDTO.getLongitude())
                .isDefault(addressDTO.getIsDefault())
                .build();

        address = userAddressRepository.save(address);

        return mapToAddressDTO(address);
    }

    public List<UserAddressDTO> getUserAddresses(Long userId) {
        return userAddressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToAddressDTO)
                .collect(Collectors.toList());
    }

    public UserAddress getAddressById(Long addressId) {
        return userAddressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        userRepository.delete(user);
    }

    @Transactional
    public User updateUser(Long userId, UpdateUserRequest request) {
        User user = getUserById(userId);

        // Update email if changed and not taken by another user
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email already exists");
            }
            user.setEmail(request.getEmail());
        }

        // Update phone if changed and not taken by another user
        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new BadRequestException("Phone number already exists");
            }
            user.setPhone(request.getPhone());
        }

        // Update password if provided (in production, hash the password)
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPassword(request.getPassword());
        }

        // Update role if provided
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        // Update status if provided
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        // Update name in profile if provided
        if (request.getName() != null) {
            UserProfile profile = userProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        UserProfile newProfile = UserProfile.builder()
                                .user(user)
                                .build();
                        return newProfile;
                    });
            profile.setName(request.getName());
            userProfileRepository.save(profile);
        }

        return userRepository.save(user);
    }

    private UserAddressDTO mapToAddressDTO(UserAddress address) {
        return UserAddressDTO.builder()
                .id(address.getId())
                .label(address.getLabel())
                .addressLine(address.getAddressLine())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .latitude(address.getLatitude())
                .longitude(address.getLongitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}
