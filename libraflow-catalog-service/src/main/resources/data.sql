-- LibraFlow Catalog seed data
INSERT INTO authors (first_name, last_name) VALUES
    ('George', 'Orwell'),
    ('J.R.R.', 'Tolkien'),
    ('Robert C.', 'Martin'),
    ('Eric', 'Evans'),
    ('Sam', 'Newman'),
    ('Martin', 'Fowler'),
    ('Karel', 'Čapek')
ON CONFLICT DO NOTHING;

INSERT INTO books (title, isbn, description, published_date, total_copies, available_copies, version) VALUES
    ('1984', '9780451524935', 'Dystopian novel about totalitarianism', '1949-06-08', 5, 5, 0),
    ('Animal Farm', '9780451526342', 'Allegorical novella reflecting events leading up to WWII', '1945-08-17', 3, 3, 0),
    ('The Lord of the Rings', '9780544003415', 'Epic high-fantasy novel', '1954-07-29', 4, 4, 0),
    ('Clean Code', '9780132350884', 'A handbook of agile software craftsmanship', '2008-08-01', 6, 6, 0),
    ('Domain-Driven Design', '9780321125217', 'Tackling complexity in the heart of software', '2003-08-22', 3, 3, 0),
    ('Building Microservices', '9781492034025', 'Designing fine-grained systems', '2021-08-10', 4, 4, 0),
    ('Patterns of Enterprise Application Architecture', '9780321127426', 'Catalog of patterns for enterprise apps', '2002-11-15', 2, 2, 0),
    ('R.U.R.', '9780486419268', 'Rossumovi univerzální roboti', '1920-01-25', 5, 5, 0)
ON CONFLICT DO NOTHING;

-- author <-> book mappings
INSERT INTO book_authors (book_id, author_id) VALUES
    ((SELECT id FROM books WHERE isbn = '9780451524935'), (SELECT id FROM authors WHERE last_name = 'Orwell')),
    ((SELECT id FROM books WHERE isbn = '9780451526342'), (SELECT id FROM authors WHERE last_name = 'Orwell')),
    ((SELECT id FROM books WHERE isbn = '9780544003415'), (SELECT id FROM authors WHERE last_name = 'Tolkien')),
    ((SELECT id FROM books WHERE isbn = '9780132350884'), (SELECT id FROM authors WHERE last_name = 'Martin')),
    ((SELECT id FROM books WHERE isbn = '9780321125217'), (SELECT id FROM authors WHERE last_name = 'Evans')),
    ((SELECT id FROM books WHERE isbn = '9781492034025'), (SELECT id FROM authors WHERE last_name = 'Newman')),
    ((SELECT id FROM books WHERE isbn = '9780321127426'), (SELECT id FROM authors WHERE last_name = 'Fowler')),
    ((SELECT id FROM books WHERE isbn = '9780486419268'), (SELECT id FROM authors WHERE last_name = 'Čapek'))
ON CONFLICT DO NOTHING;

-- genres
INSERT INTO book_genres (book_id, genre) VALUES
    ((SELECT id FROM books WHERE isbn = '9780451524935'), 'FICTION'),
    ((SELECT id FROM books WHERE isbn = '9780451524935'), 'SCIENCE_FICTION'),
    ((SELECT id FROM books WHERE isbn = '9780451526342'), 'FICTION'),
    ((SELECT id FROM books WHERE isbn = '9780544003415'), 'FANTASY'),
    ((SELECT id FROM books WHERE isbn = '9780132350884'), 'EDUCATIONAL'),
    ((SELECT id FROM books WHERE isbn = '9780321125217'), 'EDUCATIONAL'),
    ((SELECT id FROM books WHERE isbn = '9781492034025'), 'EDUCATIONAL'),
    ((SELECT id FROM books WHERE isbn = '9780321127426'), 'EDUCATIONAL'),
    ((SELECT id FROM books WHERE isbn = '9780486419268'), 'DRAMA'),
    ((SELECT id FROM books WHERE isbn = '9780486419268'), 'SCIENCE_FICTION')
ON CONFLICT DO NOTHING;
