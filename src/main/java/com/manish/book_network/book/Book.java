package com.manish.book_network.book;

import com.manish.book_network.common.BaseEntity;
import com.manish.book_network.feedback.Feedback;
import com.manish.book_network.history.BookTransactionHistory;
import com.manish.book_network.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Table(name = "book")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Book extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(name = "author_name", nullable = false)
    private String authorName;

    @Column(nullable = false, unique = true)
    private String isbn;

    @Column(length = 2000)
    private String synopsis;

    @Column(name = "book_cover")
    private String bookCover;

    // 🔥 IMPORTANT: explicit mapping + default
    @Builder.Default
    @Column(nullable = false)
    private boolean archived = false;

    // 🔥 CRITICAL FIX: column name + default
    @Builder.Default
    @Column(name = "shareable", nullable = false)
    private boolean shareable = false;

    // ================= RELATIONSHIPS =================
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Feedback> feedbacks;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookTransactionHistory> histories;

    // ================= TRANSIENT =================
    @Transient
    public double getRate() {
        if (feedbacks == null || feedbacks.isEmpty()) {
            return 0.0;
        }

        double rate = feedbacks.stream()
                .mapToDouble(Feedback::getNote)
                .average()
                .orElse(0.0);

        return Math.round(rate * 10.0) / 10.0;
    }
}
