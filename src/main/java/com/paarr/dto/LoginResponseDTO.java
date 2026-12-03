
package com.paarr.dto;

import lombok.Data;

@Data
public class LoginResponseDTO {

    private String token;
    private String refreshToken;
    private AuthUserDTO user;
}
