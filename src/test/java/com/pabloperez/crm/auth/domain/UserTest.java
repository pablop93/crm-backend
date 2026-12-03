package com.pabloperez.crm.auth.domain;

import com.pabloperez.crm.shared.error.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    private static final String EMAIL = "sales@example.com";
    private static final String PASSWORD_HASH = "test-password-hash";

    @Test
    void createGeneratesAnIdActivatesTheUserAndNormalizesTheEmail() {
        UUID managerId = UUID.randomUUID();

        User user = User.create("  Sales@Example.COM  ", PASSWORD_HASH, Role.SALES, managerId);

        assertThat(user.getId()).isNotNull();
        assertThat(user.isActive()).isTrue();
        assertThat(user.getEmail()).isEqualTo(EMAIL);
        assertThat(user.getRole()).isEqualTo(Role.SALES);
        assertThat(user.getManagerId()).isEqualTo(managerId);
        assertThat(user.getPasswordHash()).isEqualTo(PASSWORD_HASH);
    }

    @Test
    void restorePreservesTheStoredIdAndInactiveStatus() {
        UUID storedId = UUID.randomUUID();
        UUID storedManagerId = UUID.randomUUID();

        User user = User.restore(storedId, EMAIL, PASSWORD_HASH, Role.SALES, false, storedManagerId);

        assertThat(user.getId()).isEqualTo(storedId);
        assertThat(user.isActive()).isFalse();
        assertThat(user.getManagerId()).isEqualTo(storedManagerId);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void createAllowsUsersWithoutAnAssignedManager(Role role) {
        User user = User.create(EMAIL, PASSWORD_HASH, role, null);

        assertThat(user.getRole()).isEqualTo(role);
        assertThat(user.getManagerId()).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"MANAGER", "ADMIN"})
    void createRejectsAManagerAssignmentForNonSalesRoles(Role role) {
        UUID managerId = UUID.randomUUID();

        assertThatThrownBy(() -> User.create(EMAIL, PASSWORD_HASH, role, managerId))
                .isInstanceOf(BusinessRuleException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void createRejectsMissingOrBlankEmail(String email) {
        assertThatThrownBy(() -> User.create(email, PASSWORD_HASH, Role.SALES, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void createRejectsMissingOrBlankPasswordHash(String passwordHash) {
        assertThatThrownBy(() -> User.create(EMAIL, passwordHash, Role.SALES, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void usersWithTheSameIdAreEqualEvenWhenTheirStateDiffers() {
        UUID id = UUID.randomUUID();

        User activeUser = User.restore(id, EMAIL, PASSWORD_HASH, Role.SALES, true, null);
        User inactiveUser = User.restore(id, EMAIL, PASSWORD_HASH, Role.SALES, false, null);

        assertThat(activeUser).isEqualTo(inactiveUser);
        assertThat(activeUser.hashCode()).isEqualTo(inactiveUser.hashCode());
    }
}