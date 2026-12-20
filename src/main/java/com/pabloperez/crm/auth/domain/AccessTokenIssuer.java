package com.pabloperez.crm.auth.domain;

import java.util.UUID;

public interface AccessTokenIssuer {

    String issue(UUID userId, Role role);
}