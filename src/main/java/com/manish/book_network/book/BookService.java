package com.manish.book_network.book;

import com.manish.book_network.common.PageResponse;
import com.manish.book_network.exception.OperationNotPermittedException;
import com.manish.book_network.file.FileStorageService;
import com.manish.book_network.history.BookTransactionHistory;
import com.manish.book_network.history.BookTransactionHistoryRepository;
import com.manish.book_network.user.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final BookRepository bookRepository;
    private final BookTransactionHistoryRepository transactionHistoryRepository;
    private final FileStorageService fileStorageService;

    // ================= CREATE =================
    public Integer save(BookRequest request, Authentication connectedUser) {
        User user = (User) connectedUser.getPrincipal();
        Book book = bookMapper.toBook(request, user);
        return bookRepository.save(book).getId();
    }

    // ================= READ =================
    public BookResponse findById(Integer bookId) {
        return bookRepository.findById(bookId)
                .map(bookMapper::toBookResponse)
                .orElseThrow(() ->
                        new EntityNotFoundException("No book found with ID:: " + bookId));
    }

    public PageResponse<BookResponse> findAllBooks(
            int page,
            int size,
            Authentication connectedUser
    ) {
        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdDate").descending());

        User currentUser = (User) connectedUser.getPrincipal();

        Page<Book> books =
                bookRepository.findAllDisplayableBooks(pageable, currentUser);

        return PageResponse.of(books.map(bookMapper::toBookResponse));
    }

    public PageResponse<BookResponse> findAllBooksByOwner(
            int page,
            int size,
            Authentication connectedUser
    ) {
        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdDate").descending());

        Page<Book> books =
                bookRepository.findAll(
                        BookSpecification.withOwnerEmail(connectedUser.getName()),
                        pageable
                );

        return PageResponse.of(books.map(bookMapper::toBookResponse));
    }

    // ================= SHAREABLE / ARCHIVED =================
    public Integer updateShareableStatus(Integer bookId, Authentication connectedUser) {
        Book book = getOwnedBook(bookId, connectedUser);
        book.setShareable(!book.isShareable());
        return bookRepository.save(book).getId();
    }

    public Integer updateArchivedStatus(Integer bookId, Authentication connectedUser) {
        Book book = getOwnedBook(bookId, connectedUser);
        book.setArchived(!book.isArchived());
        return bookRepository.save(book).getId();
    }

    // ================= BORROW =================
    public Integer borrowBook(Integer bookId, Authentication connectedUser) {
        Book book = getBorrowableBook(bookId, connectedUser);

        if (transactionHistoryRepository.isAlreadyBorrowedByUser(
                bookId, connectedUser.getName())) {
            throw new OperationNotPermittedException("You already borrowed this book");
        }

        if (transactionHistoryRepository.isAlreadyBorrowed(bookId)) {
            throw new OperationNotPermittedException("The requested book is already borrowed");
        }

        User user = (User) connectedUser.getPrincipal();

        BookTransactionHistory history = BookTransactionHistory.builder()
                .user(user)
                .book(book)
                .returned(false)
                .returnApproved(false)
                .build();

        return transactionHistoryRepository.save(history).getId();
    }

    public Integer returnBorrowedBook(Integer bookId, Authentication connectedUser) {
        BookTransactionHistory history =
                transactionHistoryRepository
                        .findByBookIdAndUserEmail(bookId, connectedUser.getName())
                        .orElseThrow(() ->
                                new OperationNotPermittedException("You did not borrow this book"));

        history.setReturned(true);
        return transactionHistoryRepository.save(history).getId();
    }

    public Integer approveReturnBorrowedBook(Integer bookId, Authentication connectedUser) {
        getOwnedBook(bookId, connectedUser);

        BookTransactionHistory history =
                transactionHistoryRepository
                        .findByBookIdAndOwnerEmail(bookId, connectedUser.getName())
                        .orElseThrow(() ->
                                new OperationNotPermittedException("Book is not returned yet"));

        history.setReturnApproved(true);
        return transactionHistoryRepository.save(history).getId();
    }

    // ================= COVER =================
    public void uploadBookCoverPicture(
            MultipartFile file,
            Authentication connectedUser,
            Integer bookId
    ) {
        Book book = getOwnedBook(bookId, connectedUser);
        String coverPath = fileStorageService.saveFile(file, connectedUser.getName());
        book.setBookCover(coverPath);
        bookRepository.save(book);
    }

    // ================= LISTS =================
    public PageResponse<BorrowedBookResponse> findAllBorrowedBooks(
            int page,
            int size,
            Authentication connectedUser
    ) {
        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdDate").descending());

        Page<BookTransactionHistory> histories =
                transactionHistoryRepository.findAllBorrowedBooks(
                        pageable,
                        connectedUser.getName()
                );

        return PageResponse.of(histories.map(bookMapper::toBorrowedBookResponse));
    }

    public PageResponse<BorrowedBookResponse> findAllReturnedBooks(
            int page,
            int size,
            Authentication connectedUser
    ) {
        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdDate").descending());

        Page<BookTransactionHistory> histories =
                transactionHistoryRepository.findAllReturnedBooks(
                        pageable,
                        connectedUser.getName()
                );

        return PageResponse.of(histories.map(bookMapper::toBorrowedBookResponse));
    }

    // ================= HELPERS =================
    private Book getOwnedBook(Integer bookId, Authentication connectedUser) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new EntityNotFoundException("No book found with ID:: " + bookId));

        if (!book.getOwner().getEmail().equals(connectedUser.getName())) {
            throw new OperationNotPermittedException("You do not own this book");
        }
        return book;
    }

    private Book getBorrowableBook(Integer bookId, Authentication connectedUser) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new EntityNotFoundException("No book found with ID:: " + bookId));

        if (book.isArchived() || !book.isShareable()) {
            throw new OperationNotPermittedException("Book is not available for borrowing");
        }

        if (book.getOwner().getEmail().equals(connectedUser.getName())) {
            throw new OperationNotPermittedException("You cannot borrow your own book");
        }
        return book;
    }
}
