package com.example.loan_system.repository;

import com.example.loan_system.model.Loan;
import com.example.loan_system.model.LoanStatus;
import com.example.loan_system.model.LoanType;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    // ✅ 1. Prevent duplicate loan per customer + type
    boolean existsByCustomerPhoneAndLoanType(String phone, LoanType loanType);

    // ✅ 2. Fetch loans by status (for pagination API)
    Page<Loan> findByApplicationStatusIn(List<LoanStatus> statuses, Pageable pageable);

    // ✅ 3. Fetch limited loans for processing (avoid overload)
    List<Loan> findTop10ByApplicationStatus(LoanStatus status);

    // ✅ 4. Fetch all APPLIED loans (optional - if needed elsewhere)
    List<Loan> findByApplicationStatus(LoanStatus status);

    // ✅ 5. Count loans grouped by status
    @Query("""
        SELECT l.applicationStatus, COUNT(l)
        FROM Loan l
        GROUP BY l.applicationStatus
    """)
    List<Object[]> countLoansByStatus();

    // ✅ 6. Top customers (APPROVED loans only, pageable)
    @Query("""
        SELECT l.customerName, COUNT(l)
        FROM Loan l
        WHERE l.applicationStatus IN :statuses
        GROUP BY l.customerName
        ORDER BY COUNT(l) DESC
    """)
    List<Object[]> findTopCustomers(
            @Param("statuses") List<LoanStatus> statuses,
            Pageable pageable
    );

    // ✅ 7. 🚨 CRITICAL: Atomic claim for thread-safe processing
    @Modifying(clearAutomatically = true)
@Query("UPDATE Loan l SET l.applicationStatus = 'PROCESSING' WHERE l.loanId = :loanId AND l.applicationStatus = 'APPLIED'")
int claimLoan(@Param("loanId") Long loanId);
}