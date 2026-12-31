
package com.repairflow.repairflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private Long userId;
    private String userCode;
    private String fullName;
    private String email;
    private String role;
}
