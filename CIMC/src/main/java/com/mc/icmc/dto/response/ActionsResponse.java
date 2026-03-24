package com.mc.icmc.dto.response;

import java.io.Serializable;
public record ActionsResponse(
        Long actionId,
        String actionTitle
) implements Serializable { }
