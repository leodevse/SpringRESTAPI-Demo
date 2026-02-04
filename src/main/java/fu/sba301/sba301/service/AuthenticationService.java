package fu.sba301.sba301.service;



import fu.sba301.sba301.dto.LoginRequestDTO;
import fu.sba301.sba301.dto.RegisterUserDTO;
import fu.sba301.sba301.dto.UserDTO;
import fu.sba301.sba301.dto.UserDetailDTO;

import java.util.List;

public interface AuthenticationService {
    UserDTO signup(RegisterUserDTO registerUserDTO);
    UserDTO authenticate(LoginRequestDTO loginRequestDTO);
    List<UserDTO> getAllUsers();
}
