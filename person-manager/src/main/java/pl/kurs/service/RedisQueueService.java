package pl.kurs.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.kurs.config.RedisImportConfig;
import pl.kurs.model.ImportStatus;
import pl.kurs.repository.ImportStatusRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisQueueService {

    private final ImportStatusRepository importStatusRepository;
    private final StringRedisTemplate redisTemplate;
    private final RedisImportConfig importConfig;
    private final ImportQueueConsumer queueConsumer;

    public ImportStatus startImport(MultipartFile file) throws IOException {
        ImportStatus importStatus = importStatusRepository.save(new ImportStatus(file.getOriginalFilename()));

        File tempFile = File.createTempFile("import_" + importStatus.getId() + "_", ".csv");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            file.getInputStream().transferTo(fos);
        }

        redisTemplate.opsForList().rightPush(
                importConfig.getQueueKey(),
                importStatus.getId() + "," + tempFile.getAbsolutePath()
        );

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(importConfig.getLockKey(), importConfig.getLockValue(), importConfig.getLockTtl());

        if (Boolean.TRUE.equals(acquired)) {
            log.info("Lock acquired, starting queue consumer");
            queueConsumer.drainQueue();
        } else {
            log.info("Import {} added to the queue", importStatus.getId());
        }

        return importStatus;
    }
}