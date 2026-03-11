-- ══════════════════════════════════════════════════════════════
--  CinePortal – MySQL Database Schema
--  Database: cineportal_db
-- ══════════════════════════════════════════════════════════════

-- Create and select the database
CREATE DATABASE IF NOT EXISTS cineportal_db;
USE cineportal_db;

-- ── Table: movies ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS movies (
    movie_id      INT PRIMARY KEY AUTO_INCREMENT,
    title         VARCHAR(150) NOT NULL,
    genre         VARCHAR(50)  NOT NULL,
    language      VARCHAR(50)  NOT NULL,
    duration_mins INT          NOT NULL,
    release_date  DATE         NOT NULL,
    rating        DECIMAL(3,1) DEFAULT 0.0,
    poster_url    TEXT,
    description   TEXT,
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ── Table: actors ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS actors (
    actor_id    INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    dob         DATE,
    nationality VARCHAR(60),
    bio         TEXT,
    photo_url   TEXT
);

-- ── Table: movie_cast (Many-to-Many: Movie ↔ Actor) ────────────
CREATE TABLE IF NOT EXISTS movie_cast (
    movie_id INT NOT NULL,
    actor_id INT NOT NULL,
    role     VARCHAR(80),
    PRIMARY KEY (movie_id, actor_id),
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
    FOREIGN KEY (actor_id) REFERENCES actors(actor_id) ON DELETE CASCADE
);

-- ── Table: users ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    user_id       INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(60)  NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,       -- SHA-256 hash
    role          ENUM('USER','ADMIN') DEFAULT 'USER',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ── Table: theatres ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS theatres (
    theatre_id   INT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    location     VARCHAR(150) NOT NULL,
    total_seats  INT          NOT NULL
);

-- ── Table: shows ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS shows (
    show_id         INT PRIMARY KEY AUTO_INCREMENT,
    movie_id        INT          NOT NULL,
    theatre_id      INT          NOT NULL,
    show_time       DATETIME     NOT NULL,
    price           DECIMAL(8,2) NOT NULL,
    seats_available INT          NOT NULL,
    FOREIGN KEY (movie_id)   REFERENCES movies(movie_id)   ON DELETE CASCADE,
    FOREIGN KEY (theatre_id) REFERENCES theatres(theatre_id) ON DELETE CASCADE
);

-- ── Table: bookings ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS bookings (
    booking_id  INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT          NOT NULL,
    show_id     INT          NOT NULL,
    seat_number VARCHAR(10)  NOT NULL,
    amount      DECIMAL(8,2) NOT NULL,
    status      ENUM('CONFIRMED','CANCELLED','PENDING') DEFAULT 'CONFIRMED',
    booked_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)   ON DELETE CASCADE,
    FOREIGN KEY (show_id) REFERENCES shows(show_id)   ON DELETE CASCADE,
    UNIQUE KEY unique_seat (show_id, seat_number, status)  -- Prevent double-booking
);

-- ── INDEXES for performance ─────────────────────────────────────
CREATE INDEX idx_movies_genre   ON movies(genre);
CREATE INDEX idx_movies_rating  ON movies(rating DESC);
CREATE INDEX idx_bookings_user  ON bookings(user_id);
CREATE INDEX idx_bookings_show  ON bookings(show_id);
CREATE INDEX idx_shows_movie    ON shows(movie_id);

-- ── SEED DATA: Admin User (password: admin123 → SHA-256) ────────
INSERT INTO users (username, email, password_hash, role) VALUES
('Admin', 'admin@cineportal.com',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a',  -- admin123
 'ADMIN');

-- ── SEED DATA: Sample Movies ───────────────────────────────────
INSERT INTO movies (title, genre, language, duration_mins, release_date, rating, description) VALUES
('Pathaan',      'Action',  'Hindi',   146, '2023-01-25', 8.4, 'Spy thriller starring Shah Rukh Khan.'),
('Animal',       'Thriller','Hindi',   201, '2023-12-01', 7.9, 'Dark family drama with Ranbir Kapoor.'),
('Jawan',        'Drama',   'Hindi',   169, '2023-09-07', 8.1, 'Mass entertainer by Atlee featuring SRK.'),
('12th Fail',    'Drama',   'Hindi',   147, '2023-10-27', 8.6, 'True story of UPSC aspirant Manoj Sharma.'),
('Fighter',      'Action',  'Hindi',   166, '2024-01-25', 8.2, 'Air Force action drama with Hrithik Roshan.'),
('Kalki 2898 AD','Sci-Fi',  'Telugu',  181, '2024-06-27', 8.3, 'Mythological sci-fi epic featuring Prabhas.');
