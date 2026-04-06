package com.example.loan_system.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "loans",
    uniqueConstraints = @UniqueConstraint(columnNames = {"customer_phone", "loan_type"})
)
@Builder
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long loanId;

    @Column(nullable=false)
    private String customerName;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(nullable=false)
    private Double loanAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private LoanType loanType;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private LoanStatus applicationStatus;

    // ✅ CORRECT RELATIONSHIP (ONLY THIS)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id", nullable = true)
    private Agent assignedAgent;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.applicationStatus == null) {
            this.applicationStatus = LoanStatus.APPLIED;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}