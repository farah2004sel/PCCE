package com.mc.icmc.dto.response;

import java.io.Serializable;
import java.time.LocalDateTime;
public record UserResponse(
        Long id,
        String userName,
        String userEmail,
        String userFirstName,
        String userLastName,

        String userPhone,
        String userKey,
        String userCode,
        LocalDateTime userConfirmedAt,
        LocalDateTime userDateConnect,
        Long nationaliteId,
        RolesResponse role
) implements Serializable { }
