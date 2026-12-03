package com.codejudge.labs;

import com.codejudge.auth.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "labs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 64)
    private String courseCode;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 64)
    private String accessCode;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, length = 128)
    @Builder.Default
    private String allowedLanguages = "JAVA,C,PYTHON";

    @Column(nullable = false)
    @Builder.Default
    private boolean hideVerdictsUntilEnd = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "lab", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC, id ASC")
    @Builder.Default
    private List<LabProblem> problems = new ArrayList<>();

    public void addProblem(LabProblem lp) {
        problems.add(lp);
        lp.setLab(this);
    }
}
