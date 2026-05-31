package SpringBootBE.BackEnd.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

@Data
@Entity
@Table(name = "lesson_progress")
@NoArgsConstructor
@AllArgsConstructor
public class LessonProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProgressID")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EnrollmentID")
    @NotNull
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LessonID")
    @NotNull
    private Lesson lesson;

    @Column(name = "WatchedPercentage")
    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private BigDecimal watchedPercentage;

    @Column(name = "IsCompleted")
    private Boolean isCompleted;

    @Column(name = "LastWatchedAt")
    private LocalDateTime lastWatchedAt;
}

