CREATE DATABASE IF NOT EXISTS srm_parking_db;
USE srm_parking_db;

DROP TABLE IF EXISTS smart_notifications;
DROP TABLE IF EXISTS vehicle_images;
DROP TABLE IF EXISTS blacklist_entries;
DROP TABLE IF EXISTS gate_events;
DROP TABLE IF EXISTS ai_predictions;
DROP TABLE IF EXISTS qr_passes;
DROP TABLE IF EXISTS booking_history;
DROP TABLE IF EXISTS slot_reservations;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS user_accounts;
DROP TABLE IF EXISTS parking_zones;
DROP TABLE IF EXISTS parking_logs;
DROP TABLE IF EXISTS parking_passes;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS parking_slots;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_number VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    department VARCHAR(20) NOT NULL,
    year_of_study INT NOT NULL,
    CONSTRAINT chk_students_year CHECK (year_of_study BETWEEN 1 AND 5)
);

CREATE TABLE vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_plate VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(20) NOT NULL,
    model VARCHAR(60) NOT NULL,
    color VARCHAR(40) NOT NULL,
    space_consumption_size INT NOT NULL DEFAULT 2,
    student_id BIGINT NOT NULL,
    CONSTRAINT fk_vehicles_students FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE parking_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_code VARCHAR(20) NOT NULL UNIQUE,
    zone_name VARCHAR(80) NOT NULL,
    zone_code VARCHAR(40),
    block_name VARCHAR(40),
    iot_sensor_id VARCHAR(40),
    latitude DOUBLE,
    longitude DOUBLE,
    vehicle_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
);

CREATE TABLE parking_passes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_passes_vehicles FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    CONSTRAINT fk_passes_slots FOREIGN KEY (slot_id) REFERENCES parking_slots(id),
    CONSTRAINT chk_pass_dates CHECK (valid_to >= valid_from)
);

CREATE TABLE parking_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME NULL,
    CONSTRAINT fk_logs_vehicles FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    CONSTRAINT fk_logs_slots FOREIGN KEY (slot_id) REFERENCES parking_slots(id)
);

CREATE TABLE parking_zones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    zone_type VARCHAR(30) NOT NULL,
    capacity INT NOT NULL,
    occupied INT NOT NULL DEFAULT 0,
    ev_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    faculty_priority BOOLEAN NOT NULL DEFAULT FALSE,
    nearest_gate VARCHAR(80) NOT NULL,
    landmark VARCHAR(140),
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL
);

CREATE TABLE user_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    otp_code VARCHAR(10),
    otp_expires_at DATETIME,
    last_login_at DATETIME
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE slot_reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    reserved_from DATETIME NOT NULL,
    reserved_until DATETIME NOT NULL,
    reserved_for_role VARCHAR(20) NOT NULL,
    status VARCHAR(28) NOT NULL DEFAULT 'CONFIRMED',
    qr_payload VARCHAR(255),
    CONSTRAINT fk_reservations_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_reservations_slot FOREIGN KEY (slot_id) REFERENCES parking_slots(id)
);

CREATE TABLE booking_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    started_at DATETIME NOT NULL,
    ended_at DATETIME,
    duration_minutes INT,
    status VARCHAR(28) NOT NULL,
    CONSTRAINT fk_history_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_history_slot FOREIGN KEY (slot_id) REFERENCES parking_slots(id)
);

CREATE TABLE qr_passes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT NOT NULL,
    qr_payload VARCHAR(255) NOT NULL,
    issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME NOT NULL,
    verified_at DATETIME,
    status VARCHAR(28) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_qr_reservation FOREIGN KEY (reservation_id) REFERENCES slot_reservations(id)
);

CREATE TABLE ai_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    zone_name VARCHAR(80) NOT NULL,
    prediction_time DATETIME NOT NULL,
    predicted_occupancy_percent DOUBLE NOT NULL,
    congestion_score DOUBLE NOT NULL,
    peak_window VARCHAR(40) NOT NULL,
    recommendation VARCHAR(120) NOT NULL
);

CREATE TABLE gate_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_plate VARCHAR(20) NOT NULL,
    gate_type VARCHAR(30) NOT NULL,
    direction VARCHAR(10) NOT NULL,
    event_time DATETIME NOT NULL,
    authorized BOOLEAN NOT NULL,
    verification_mode VARCHAR(80),
    notes VARCHAR(180)
);

CREATE TABLE blacklist_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_plate VARCHAR(20) NOT NULL UNIQUE,
    reason VARCHAR(160) NOT NULL,
    created_at DATETIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE vehicle_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_plate VARCHAR(20) NOT NULL,
    image_path VARCHAR(260) NOT NULL,
    ocr_confidence VARCHAR(40),
    captured_at DATETIME NOT NULL
);

CREATE TABLE smart_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient VARCHAR(80) NOT NULL,
    title VARCHAR(80) NOT NULL,
    message VARCHAR(280) NOT NULL,
    channel VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    delivered BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_vehicles_student_id ON vehicles(student_id);
CREATE INDEX idx_passes_vehicle_status ON parking_passes(vehicle_id, status);
CREATE INDEX idx_slots_vehicle_status ON parking_slots(vehicle_type, status);
CREATE INDEX idx_slots_zone_status ON parking_slots(zone_name, status);
CREATE INDEX idx_logs_vehicle_exit ON parking_logs(vehicle_id, exit_time);
CREATE INDEX idx_gate_events_time ON gate_events(event_time);
CREATE INDEX idx_ai_predictions_zone_time ON ai_predictions(zone_name, prediction_time);
