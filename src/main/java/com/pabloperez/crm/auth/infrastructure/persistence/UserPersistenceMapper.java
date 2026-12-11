package com.pabloperez.crm.auth.infrastructure.persistence;

import com.pabloperez.crm.auth.domain.User;

final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    static UserEntity toEntity(User user) {
        return new UserEntity(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole(),
                user.isActive(),
                user.getManagerId()
        );
    }

    static User toDomain(UserEntity entity) {
        return User.restore(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getRole(),
                entity.isActive(),
                entity.getManagerId()
        );
    }
}