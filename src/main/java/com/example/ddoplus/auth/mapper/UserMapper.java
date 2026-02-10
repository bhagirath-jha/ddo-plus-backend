package com.example.ddoplus.auth.mapper;

import com.example.ddoplus.auth.dto.LoginResponse;
import com.example.ddoplus.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "message", ignore = true)
    @Mapping(target = "authToken", ignore = true)
    @Mapping(target = "roles", ignore = true)
    LoginResponse userToLoginResponse(User user);
}
