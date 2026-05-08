package org.stepan.multitool.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    private Long id;
    private String username;
    private String email;
    private String token;
    private LocalDateTime tokenExpiresAt;
}

