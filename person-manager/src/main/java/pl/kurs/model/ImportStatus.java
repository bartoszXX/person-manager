package pl.kurs.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ImportStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private LocalDateTime submitDate;
    private LocalDateTime startDate;
    private LocalDateTime finishDate;
    @Enumerated(EnumType.STRING)
    private Status status;
    private int processed;
    private String fileName;
    private String failedReason;

    public ImportStatus(String fileName) {
        this.submitDate = LocalDateTime.now();
        this.status = Status.PENDING;
        this.fileName = fileName;
    }

    public enum Status {
        PENDING, PROCESSING, FAILED, SUCCESS
    }
}
