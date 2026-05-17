package com.salygin.ticketservice.repository;

import com.salygin.ticketservice.entity.User;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RegisterBeanMapper(User.class)
public interface UserRepository {

    @SqlUpdate("""
        INSERT INTO users (email, password, role, blocked)
        VALUES (:email, :password, :role, :blocked)
    """)
    @GetGeneratedKeys
    UUID create(
            @Bind("email") String email,
            @Bind("password") String password,
            @Bind("role") String role,
            @Bind("blocked") Boolean blocked
    );

    @SqlQuery("""
        SELECT *
        FROM users
        WHERE id = :id
    """)
    Optional<User> findById(@Bind("id") UUID id);

    @SqlQuery("""
        SELECT *
        FROM users
        LIMIT :limit OFFSET :offset
    """)
    List<User> findAll(
            @Bind("limit") int limit,
            @Bind("offset") int offset
    );

    @SqlUpdate("""
        UPDATE users
        SET email = :email,
            password = :password,
            role = :role,
            blocked = :blocked
        WHERE id = :id
    """)
    int update(
            @Bind("id") UUID id,
            @Bind("email") String email,
            @Bind("password") String password,
            @Bind("role") String role,
            @Bind("blocked") Boolean blocked
    );

    @SqlUpdate("""
        DELETE FROM users
        WHERE id = :id
    """)
    int delete(@Bind("id") UUID id);

    @SqlQuery("""
        SELECT EXISTS(SELECT 1 FROM users WHERE id = :id)
    """)
    boolean existsById(@Bind("id") UUID id);

    @SqlUpdate("""
        UPDATE users
        SET blocked = TRUE
        WHERE id = :id
    """)
    void block(@Bind("id") UUID id);

    @SqlUpdate("""
        UPDATE users
        SET blocked = FALSE
        WHERE id = :id
    """)
    void unblock(@Bind("id") UUID id);

    @SqlQuery("""
        SELECT *
        FROM users
        WHERE email = :email
    """)
    Optional<User> findByEmail(@Bind("email") String email);
}

