package pl.kurs.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.kurs.model.ImportStatus;
import pl.kurs.repository.ImportStatusRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportStatusService {

    private final ImportStatusRepository importStatusRepository;

    @Transactional(readOnly = true, isolation = Isolation.READ_UNCOMMITTED)
    public ImportStatus findById(long id) {
        return importStatusRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("ImportStatus id %d not found".formatted(id)));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateToSuccess(long id, int processed) {
        ImportStatus status = importStatusRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("ImportStatus id %d not found".formatted(id)));
        status.setFinishDate(LocalDateTime.now());
        status.setStatus(ImportStatus.Status.SUCCESS);
        status.setProcessed(processed);
        importStatusRepository.saveAndFlush(status);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateToProcessing(long id) {
        ImportStatus status = importStatusRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("ImportStatus id %d not found".formatted(id)));
        status.setStartDate(LocalDateTime.now());
        status.setStatus(ImportStatus.Status.PROCESSING);
        importStatusRepository.saveAndFlush(status);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProgress(long id, int progress) {
        ImportStatus status = importStatusRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("ImportStatus id %d not found".formatted(id)));
        status.setProcessed(progress);
        importStatusRepository.saveAndFlush(status);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateToFailed(long id, String failedReason, int processed) {
        ImportStatus status = importStatusRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("ImportStatus id %d not found".formatted(id)));
        status.setFinishDate(LocalDateTime.now());
        status.setStatus(ImportStatus.Status.FAILED);
        status.setFailedReason(failedReason);
        status.setProcessed(processed);
        importStatusRepository.saveAndFlush(status);
    }
}
