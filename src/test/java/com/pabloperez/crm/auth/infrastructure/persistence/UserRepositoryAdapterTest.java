package com.pabloperez.crm.auth.infrastructure.persistence;

import com.pabloperez.crm.TestcontainersConfiguration;
import com.pabloperez.crm.auth.domain.Role;
import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import com.pabloperez.crm.shared.error.BusinessRuleException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class UserRepositoryAdapterTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndFindsAnInactiveSalesUserByEmail() {
        User manager = User.create(
                "manager@example.com", "manager-password-hash", Role.MANAGER, null
        );
        userRepository.save(manager);
        entityManager.flush();

        User salesUser = User.restore(
                UUID.randomUUID(), "sales@example.com", "sales-password-hash",
                Role.SALES, false, manager.getId()
        );
        userRepository.save(salesUser);

        entityManager.flush();
        entityManager.clear();

        User found = userRepository.findByEmail("sales@example.com").orElseThrow();

        assertThat(found.getId()).isEqualTo(salesUser.getId());
        assertThat(found.getEmail()).isEqualTo(salesUser.getEmail());
        assertThat(found.getPasswordHash()).isEqualTo(salesUser.getPasswordHash());
        assertThat(found.getRole()).isEqualTo(Role.SALES);
        assertThat(found.isActive()).isFalse();
        assertThat(found.getManagerId()).isEqualTo(manager.getId());
        assertThat(userRepository.existsByEmail("sales@example.com")).isTrue();
    }

    @Test
    void returnsEmptyAndFalseWhenEmailDoesNotExist() {
        String email = "missing@example.com";

        assertThat(userRepository.findByEmail(email)).isEmpty();
        assertThat(userRepository.existsByEmail(email)).isFalse();
    }

    @Test
    void rejectsDuplicateEmailAfterNormalization() {
        User first = User.create(
                "sales@example.com",
                "first-hash",
                Role.SALES,
                null
        );

        User duplicate = User.create(
                "  Sales@Example.COM  ",
                "second-hash",
                Role.MANAGER,
                null
        );

        userRepository.save(first);

        assertThatThrownBy(() -> userRepository.save(duplicate))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Email is already registered");
    }
}
