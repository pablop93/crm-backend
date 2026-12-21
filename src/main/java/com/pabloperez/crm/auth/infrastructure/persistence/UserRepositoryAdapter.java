package com.pabloperez.crm.auth.infrastructure.persistence;

import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;
import org.springframework.stereotype.Repository;

import com.pabloperez.crm.shared.error.BusinessRuleException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

@Repository
class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository jpaRepository;

    UserRepositoryAdapter(SpringDataUserRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        UserEntity entity = UserPersistenceMapper.toEntity(user);

        try {
            UserEntity savedEntity = jpaRepository.saveAndFlush(entity);
            return UserPersistenceMapper.toDomain(savedEntity);

        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException violation
                    && "uk_users_email".equals(violation.getConstraintName())) {

                throw new BusinessRuleException("Email is already registered");
            }

            throw ex;
        }
    }

    @Override
    public Optional<User> findByEmail(String normalizedEmail) {
        return jpaRepository.findByEmail(normalizedEmail)
                .map(UserPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String normalizedEmail) {
        return jpaRepository.existsByEmail(normalizedEmail);
    }
}
