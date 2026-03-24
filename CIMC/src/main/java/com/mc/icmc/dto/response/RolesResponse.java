package com.mc.icmc.dto.response;

import java.io.Serializable;
import java.util.List;
public record RolesResponse(
        Long roleId,
        String roleName,
        List<ModulesResponse> modules
) implements Serializable { }
