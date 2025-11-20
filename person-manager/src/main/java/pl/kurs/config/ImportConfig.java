package pl.kurs.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@RequiredArgsConstructor
public class ImportConfig {
    private final PeopleImportConfig peopleImportConfig;

    @Bean
    public Executor peopleImportExecutor() {
        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(peopleImportConfig.getCorePoolSize());
        executor.setMaxPoolSize(peopleImportConfig.getMaxPoolSize());
        executor.setQueueCapacity(peopleImportConfig.getQueueCapacity());
        executor.setThreadNamePrefix(peopleImportConfig.getThreadNamePrefix());
        executor.initialize();
        return executor;
    }
}
