package pl.kurs.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import pl.kurs.config.RedisImportConfig;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportQueueConsumer {

    private final StringRedisTemplate redisTemplate;
    private final RedisImportConfig importConfig;
    private final ImportService importService;

    @Async("peopleImportExecutor")
    public void drainQueue() {
        log.info("Queue consumer started");
        try {
            String item;
            while ((item = redisTemplate.opsForList().leftPop(importConfig.getQueueKey())) != null) {
                String[] data = item.split(",");
                long nextId = Long.parseLong(data[0]);
                String path = data[1];

                try (InputStream in = new FileInputStream(path)) {
                    importService.importPerson(in, nextId);
                } catch (Exception e) {
                    log.error("Import failed for id: {}", nextId, e);
                } finally {
                    deleteFile(path);
                }
            }
        } finally {
            redisTemplate.delete(importConfig.getLockKey());
            log.info("Queue consumer finished, lock released");
        }
    }

    private void deleteFile(String path) {
        try {
            if (Files.deleteIfExists(Paths.get(path))) {
                log.info("Deleted file: {}", path);
            } else {
                log.warn("File not found: {}", path);
            }
        } catch (IOException e) {
            log.error("Failed to delete file: {}", path, e);
        }
    }
}
