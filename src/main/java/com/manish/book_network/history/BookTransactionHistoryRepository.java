package com.manish.book_network.history;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BookTransactionHistoryRepository
        extends JpaRepository<BookTransactionHistory, Integer> {

    // ================= CHECKS =================

    @Query("""
        SELECT COUNT(bth) > 0
        FROM BookTransactionHistory bth
        WHERE bth.book.id = :bookId
          AND bth.user.email = :email
          AND bth.returnApproved = false
    """)
    boolean isAlreadyBorrowedByUser(Integer bookId, String email);

    @Query("""
        SELECT COUNT(bth) > 0
        FROM BookTransactionHistory bth
        WHERE bth.book.id = :bookId
          AND bth.returnApproved = false
    """)
    boolean isAlreadyBorrowed(Integer bookId);

    // ================= SINGLE RECORD =================

    @Query("""
        SELECT bth
        FROM BookTransactionHistory bth
        WHERE bth.book.id = :bookId
          AND bth.user.email = :email
          AND bth.returned = false
          AND bth.returnApproved = false
    """)
    Optional<BookTransactionHistory> findByBookIdAndUserEmail(
            Integer bookId,
            String email
    );

    @Query("""
        SELECT bth
        FROM BookTransactionHistory bth
        WHERE bth.book.id = :bookId
          AND bth.book.owner.email = :email
          AND bth.returned = true
          AND bth.returnApproved = false
    """)
    Optional<BookTransactionHistory> findByBookIdAndOwnerEmail(
            Integer bookId,
            String email
    );

    // ================= LISTS =================

    @Query("""
        SELECT bth
        FROM BookTransactionHistory bth
        WHERE bth.user.email = :email
    """)
    Page<BookTransactionHistory> findAllBorrowedBooks(
            Pageable pageable,
            String email
    );

    @Query("""
        SELECT bth
        FROM BookTransactionHistory bth
        WHERE bth.book.owner.email = :email
    """)
    Page<BookTransactionHistory> findAllReturnedBooks(
            Pageable pageable,
            String email
    );
}
