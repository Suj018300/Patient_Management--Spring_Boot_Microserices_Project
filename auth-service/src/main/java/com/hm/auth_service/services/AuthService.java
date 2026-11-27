package com.hm.auth_service.services;

import com.hm.auth_service.dtos.UserDto;

public interface AuthService {

    UserDto registerUser (UserDto userDto);

    //promote guest user to admin user role
    String promoteToAdmin(String email);

}
