package pl.kurs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import pl.kurs.model.AppUser;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    @Query("SELECT u FROM AppUser u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<AppUser> findByUsernameWithRoles(String username);

    @Modifying
    @Query("""
                UPDATE AppUser u
                SET u.failedLoginAttempts =
                    CASE
                        WHEN u.lastFailedLogin IS NOT NULL AND u.lastFailedLogin > :cutoff
                            THEN u.failedLoginAttempts + 1
                        ELSE 1
                    END,
                    u.lastFailedLogin = :now,
                    u.accountLockedUntil =
                        CASE
                            WHEN (
                                u.lastFailedLogin IS NOT NULL AND u.lastFailedLogin > :cutoff AND u.failedLoginAttempts + 1 >= 3
                            ) THEN :lockUntil
                            ELSE u.accountLockedUntil
                        END
                WHERE u.username = :username
            """)
    void updateFailedLoginMeta(String username, LocalDateTime now, LocalDateTime cutoff, LocalDateTime lockUntil);

    @Modifying
    @Query("""
                UPDATE AppUser u
                SET u.failedLoginAttempts = 0,
                    u.lastFailedLogin = null,
                    u.accountLockedUntil = null
                WHERE u.username = :username
            """)
    void resetLoginMeta(String username);

}
