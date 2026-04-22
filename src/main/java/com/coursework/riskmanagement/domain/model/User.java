package com.coursework.riskmanagement.domain.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
    @Builder.Default
    private boolean enabled = true;
    private LocalDateTime createdAt;
}
