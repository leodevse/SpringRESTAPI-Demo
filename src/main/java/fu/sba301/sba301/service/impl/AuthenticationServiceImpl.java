package fu.sba301.sba301.service.impl;


import fu.sba301.sba301.dto.LoginRequestDTO;
import fu.sba301.sba301.dto.RegisterUserDTO;
import fu.sba301.sba301.dto.UserDTO;
import fu.sba301.sba301.dto.UserDetailDTO;
import fu.sba301.sba301.entity.Role;
import fu.sba301.sba301.entity.User;
import fu.sba301.sba301.repository.RoleRepository;
import fu.sba301.sba301.repository.UserRepository;
import fu.sba301.sba301.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    public AuthenticationServiceImpl(AuthenticationManager authenticationManager,
                                     PasswordEncoder passwordEncoder,
                                     UserRepository userRepository,
                                     RoleRepository roleRepository
                                    ) {
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

//    @Override
//    public UserDTO signup(RegisterUserDTO registerUserDTO) {
//        UserDTO userDTO = new UserDTO();
//        userDTO.setFullName(registerUserDTO.getFullName());
//        userDTO.setEmail(registerUserDTO.getEmail());
//        userDTO.setPassword(passwordEncoder.encode(registerUserDTO.getPassword()));
//        User user = new User(
//                userDTO.getFullName(),
//                passwordEncoder.encode(registerUserDTO.getPassword()),
//                userDTO.getEmail(),
//                new Role(1, "USER"));
//
//        User savedUser = userRepository.save(user);
//        userDTO.setRole(user.getRole().getName());
//        userDTO.setRoleId(user.getRole().getId());
//        userDTO.setUserId(savedUser.getUserId());
//        return userDTO;
//
//    }
    @Override
    public UserDTO signup(RegisterUserDTO registerUserDTO) {
        // tìm hoặc tạo role USER
        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role("USER")));

        // tạo entity User
        User user = new User(
                registerUserDTO.getFullName(),
                passwordEncoder.encode(registerUserDTO.getPassword()),
                registerUserDTO.getEmail(),
                userRole
        );

        User savedUser = userRepository.save(user);

        // map sang UserDTO
        UserDTO userDTO = new UserDTO();
        userDTO.setUserId(savedUser.getUserId());
        userDTO.setFullName(savedUser.getUsername());
        userDTO.setEmail(savedUser.getEmail());
        userDTO.setRoleId(savedUser.getRole().getId());
        userDTO.setRole(savedUser.getRole().getName());
        // KHÔNG trả password thật ra ngoài
        userDTO.setPassword(null);

        return userDTO;
    }

    @Override
    public UserDTO authenticate(LoginRequestDTO loginRequestDTO) {
        // Xác thực thông tin đăng nhập với Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.getEmail(),
                        loginRequestDTO.getPassword()
                )
        );
        // Tìm user theo email
        var optionalUser = userRepository.findByEmail(loginRequestDTO.getEmail());
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with email: " + loginRequestDTO.getEmail());
        }

        var user = optionalUser.get();
        UserDTO userDTO = new UserDTO(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getRole().getId(),
                user.getRole().getName()
        );

        return userDTO;
    }

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            return List.of();
        }
        return users.stream().map(user -> new UserDTO(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getRole().getId(),
                user.getRole().getName()
        )).toList();
    }
}
