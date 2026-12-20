package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.User;

public record LoginCommand(String email, String password) {

    public LoginCommand {
        email = User.normalizeEmail(email);
        PasswordValidation.validate(password);
    }

    @Override
    public String toString() {
        return "LoginCommand[redacted]";
    }
}
