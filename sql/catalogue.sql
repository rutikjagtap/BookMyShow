
CREATE DATABASE IF NOT EXISTS Bookmyshow;
USE Bookmyshow;

-- 1. Movie
CREATE TABLE IF NOT EXISTS bms_movie (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         title VARCHAR(120) NOT NULL,
                                         duration_minutes INT NOT NULL
);

-- 2. Customer
CREATE TABLE IF NOT EXISTS bms_customer (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            name VARCHAR(120) NOT NULL,
                                            email VARCHAR(120) NOT NULL UNIQUE
);

-- 3. Theatre
CREATE TABLE IF NOT EXISTS bms_theatre (
                                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                           name VARCHAR(100) NOT NULL,
                                           city VARCHAR(100) NOT NULL,
                                           UNIQUE(name, city)
);

-- 4. Theatre Seat
CREATE TABLE IF NOT EXISTS bms_theatre_seat (
                                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                theatre_id BIGINT NOT NULL,
                                                label VARCHAR(8) NOT NULL,
                                                tier VARCHAR(20) NOT NULL,

                                                UNIQUE(theatre_id, label),

                                                FOREIGN KEY (theatre_id)
                                                    REFERENCES bms_theatre(id)
);

-- 5. Show
CREATE TABLE IF NOT EXISTS bms_show (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        movie_id BIGINT NOT NULL,
                                        theatre_id BIGINT NOT NULL,
                                        starts_at DATETIME NOT NULL,

                                        UNIQUE(theatre_id, starts_at),

                                        FOREIGN KEY (movie_id)
                                            REFERENCES bms_movie(id),

                                        FOREIGN KEY (theatre_id)
                                            REFERENCES bms_theatre(id)
);

-- 6. Show Seat
CREATE TABLE IF NOT EXISTS bms_show_seat (
                                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                             show_id BIGINT NOT NULL,
                                             physical_seat_id BIGINT NOT NULL,
                                             price_rupees INT NOT NULL,
                                             status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',

                                             UNIQUE(show_id, physical_seat_id),

                                             FOREIGN KEY (show_id)
                                                 REFERENCES bms_show(id),

                                             FOREIGN KEY (physical_seat_id)
                                                 REFERENCES bms_theatre_seat(id)
);

-- 7. Account
CREATE TABLE IF NOT EXISTS bms_account (
                                           customer_id BIGINT PRIMARY KEY,
                                           password_hash VARCHAR(100) NOT NULL,
                                           is_admin BOOLEAN NOT NULL DEFAULT FALSE,

                                           FOREIGN KEY (customer_id)
                                               REFERENCES bms_customer(id)
);

-- 8. Booking
CREATE TABLE IF NOT EXISTS bms_booking (
                                           ref CHAR(36) PRIMARY KEY,
                                           customer_id BIGINT NOT NULL,
                                           show_id BIGINT NOT NULL,
                                           state VARCHAR(12) NOT NULL,
                                           expires_at BIGINT NOT NULL,
                                           created_at BIGINT NOT NULL,

                                           FOREIGN KEY (customer_id)
                                               REFERENCES bms_customer(id),

                                           FOREIGN KEY (show_id)
                                               REFERENCES bms_show(id)
);

-- 9. Booking Line
CREATE TABLE IF NOT EXISTS bms_booking_line (
                                                booking_ref CHAR(36) NOT NULL,
                                                show_seat_id BIGINT NOT NULL,
                                                price_rupees INT NOT NULL,

                                                PRIMARY KEY (booking_ref, show_seat_id),

                                                FOREIGN KEY (booking_ref)
                                                    REFERENCES bms_booking(ref),

                                                FOREIGN KEY (show_seat_id)
                                                    REFERENCES bms_show_seat(id)
);

-- 10. Claim
CREATE TABLE IF NOT EXISTS bms_claim (
                                         seat_id BIGINT PRIMARY KEY,
                                         ref CHAR(36) NOT NULL,
                                         deadline BIGINT DEFAULT NULL,

                                         FOREIGN KEY (seat_id)
                                             REFERENCES bms_show_seat(id),

                                         FOREIGN KEY (ref)
                                             REFERENCES bms_booking(ref)
);
