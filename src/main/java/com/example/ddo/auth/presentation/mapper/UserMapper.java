package com.example.ddo.auth.presentation.mapper;

import com.example.ddo.auth.domain.entity.User;
import com.example.ddo.auth.presentation.dto.LoginResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    
    @Mapping(target = "message", ignore = true) // message is set manually in use case
    @Mapping(target = "authToken", ignore = true) // authToken is generated manually in use case
    @Mapping(target = "roles", ignore = true) // roles are fetched and set manually in use case
    LoginResponse userToLoginResponse(User user);
}
