package pl.kurs.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.kurs.model.ImportStatus;
import pl.kurs.model.dto.ImportStatusDto;
import pl.kurs.service.ImportStatusService;
import pl.kurs.service.RedisQueueService;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/import")
@RequiredArgsConstructor
@Slf4j
public class ImportController {

    private final ImportStatusService importStatusService;
    private final RedisQueueService redisQueueService;

    @PostMapping
    public ResponseEntity<ImportStatusDto> importPeople(@RequestPart("people") MultipartFile file) throws IOException {
        log.info("importPeople({})", file);
        ImportStatus actualImport = redisQueueService.startImport(file);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ImportStatusDto.toDto(actualImport));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImportStatusDto> getImportStatus(@PathVariable int id) {
        log.info("getImportStatus({})", id);
        return ResponseEntity.status(HttpStatus.OK).body(ImportStatusDto.toDto(importStatusService.findById(id)));
    }

}
