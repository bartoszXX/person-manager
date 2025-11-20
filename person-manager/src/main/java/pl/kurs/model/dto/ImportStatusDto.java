package pl.kurs.model.dto;

import pl.kurs.model.ImportStatus;

import java.time.LocalDateTime;


public record ImportStatusDto(long id, LocalDateTime submitDate, LocalDateTime startDate, LocalDateTime finishDate,
                              String status, int processed, String fileName, String failedReason) {
    public static ImportStatusDto toDto(ImportStatus importStatus) {
        return new ImportStatusDto(importStatus.getId(),
                importStatus.getSubmitDate(),
                importStatus.getStartDate(),
                importStatus.getFinishDate(),
                importStatus.getStatus().name(),
                importStatus.getProcessed(),
                importStatus.getFileName(),
                importStatus.getFailedReason());
    }
}
