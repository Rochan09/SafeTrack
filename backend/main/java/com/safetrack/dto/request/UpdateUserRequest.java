package com.safetrack.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    /** Optional new password — if blank, password remains unchanged */
    private String password;

    /** Optional role change — only ADMIN can set this */
    private String roleName;
}
