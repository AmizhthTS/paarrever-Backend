
package com.paarr.dto;

import java.util.List;
import lombok.Data;

@Data
public class AuthUserDTO {

    private Long id;
    private String name;
    private String email;
    private String role;
    private List<String> permissions;
}
