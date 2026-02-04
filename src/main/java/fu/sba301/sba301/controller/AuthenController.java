package fu.sba301.sba301.controller;

import fu.sba301.sba301.dto.LoginRequestDTO;
import fu.sba301.sba301.dto.LoginResponse;
import fu.sba301.sba301.dto.RegisterUserDTO;
import fu.sba301.sba301.dto.UserDTO;
import fu.sba301.sba301.service.AuthenticationService;
import fu.sba301.sba301.service.impl.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenController {
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    public AuthenController(JwtService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }
    @PostMapping("/signin")
    public ResponseEntity<UserDTO> register(@RequestBody RegisterUserDTO registerUserDTO){
        UserDTO userDTO = authenticationService.signup(registerUserDTO);
        return ResponseEntity.ok(userDTO);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequestDTO loginRequestDTO) {
        UserDTO userDTO = authenticationService.authenticate(loginRequestDTO);
        String token = jwtService.generateToken(userDTO);
        LoginResponse loginResponse = new LoginResponse(token, jwtService.getJwtExpiration());
        return ResponseEntity.ok(loginResponse);
    }
}
