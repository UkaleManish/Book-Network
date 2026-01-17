package com.manish.book_network.book;

import org.springframework.data.jpa.domain.Specification;

public class BookSpecification {

    private BookSpecification() {
        // utility class
    }

    public static Specification<Book> withOwnerEmail(String email) {
        return (root, query, cb) ->
                cb.equal(root.get("owner").get("email"), email);
    }
}

