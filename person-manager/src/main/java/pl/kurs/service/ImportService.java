package pl.kurs.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kurs.facade.PersonFacade;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportService {

    private final Map<String, PersonFacade> facades;
    private final JdbcTemplate jdbcTemplate;
    private final ImportStatusService importStatusService;


    @Transactional
    public void importPerson(InputStream inputStream, long id) {
        log.info("importPerson({}, {})", inputStream, id);
        AtomicInteger counter = new AtomicInteger(0);
        AtomicLong start = new AtomicLong(System.currentTimeMillis());

        try {
            importStatusService.updateToProcessing(id);
            new BufferedReader(new InputStreamReader(inputStream))
                    .lines()
                    .map(line -> line.split(","))
                    .peek(command -> countTime(counter, start, id))
                    .forEach(this::save);

            importStatusService.updateToSuccess(id, counter.get());
        } catch (Exception e) {
            log.error("Import failed for id: {}", id, e);
            importStatusService.updateToFailed(id, e.getMessage(), counter.get());
            throw new IllegalStateException(e);
        }
    }

    private void countTime(AtomicInteger counter, AtomicLong start, long id) {
        int progress = counter.incrementAndGet();
        if (progress % 50_000 == 0) {
            log.info("Imported {} in {} ms", counter, (System.currentTimeMillis() - start.get()));
            start.set(System.currentTimeMillis());
            importStatusService.updateProgress(id, progress);
        }
    }

    private void save(String[] args) {
        String classType = args[0].toLowerCase();
        PersonFacade facade = facades.get(classType + "Facade");

        jdbcTemplate.update(facade.getImportSQL(), facade.mapCsvArgsToSqlParams(args));
    }
}
