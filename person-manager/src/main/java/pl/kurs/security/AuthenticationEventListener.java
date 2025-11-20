package pl.kurs.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.kurs.repository.AppUserRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthenticationEventListener {

    private final AppUserRepository userRepository;

    @Transactional
    @EventListener
    public void handleFailure(AuthenticationFailureBadCredentialsEvent event) {
        log.info("handleFailure({})", event);

        String username = event.getAuthentication().getName();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusMinutes(5);
        LocalDateTime lockUntil = now.plusMinutes(10);

        userRepository.updateFailedLoginMeta(username, now, cutoff, lockUntil);
    }

    @Transactional
    @EventListener
    public void handleSuccess(AuthenticationSuccessEvent event) {
        log.info("handleSuccess({})", event);

        String username = event.getAuthentication().getName();

        userRepository.resetLoginMeta(username);
    }
}
