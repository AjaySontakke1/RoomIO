package com.roomio.authentication.dto;

import com.roomio.owner.enums.OwnerType;
import com.roomio.role.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;

    private String phone;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    @NotNull
    private RoleName role;

    // Student details
    private String collegeName;
    private String course;
    private String studyYear;

    // Owner details
    private OwnerType ownerType;
    private String businessName;
    private String address;
}
