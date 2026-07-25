package com.wateedunexus.dto;

import com.wateedunexus.model.Role;
import com.wateedunexus.model.User;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class UserDtos {

    /** Safe view of a user (never exposes the password hash). */
    public record UserView(Long id, String fullName, String email, String role, boolean enabled,
                           List<String> permissions, Long schoolId, List<Long> grantedSchoolIds) {
        public static UserView of(User u) {
            return new UserView(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(),
                    u.isEnabled(), u.grantedPermissions(), u.getSchoolId(), u.grantedSchoolIdList());
        }
    }

    /** Create/update payload. On update, a blank password means "keep current". */
    public record UserUpsertRequest(
            @NotBlank String fullName,
            @NotBlank String email,
            String password,
            Role role,
            Boolean enabled) {
    }
}
