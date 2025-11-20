package pl.kurs.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "redis.import")
@Data
@NoArgsConstructor
public class RedisImportConfig {
    private String lockKey;
    private String lockValue;
    private String queueKey;
    private Duration lockTtl;
}
