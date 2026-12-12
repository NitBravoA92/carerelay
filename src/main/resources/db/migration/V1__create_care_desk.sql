CREATE TABLE person (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(200) NOT NULL,
    street_address VARCHAR(300) NOT NULL,
    phone_number VARCHAR(40) NOT NULL,
    mobility VARCHAR(32) NOT NULL,
    crew_note VARCHAR(1000) NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_person_mobility CHECK (mobility IN ('WALKING', 'WHEELCHAIR', 'STRETCHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE incident (
    id BIGINT NOT NULL AUTO_INCREMENT,
    person_id BIGINT NOT NULL,
    urgency VARCHAR(32) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    opened_by_username VARCHAR(100) NOT NULL,
    incident_status VARCHAR(32) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_incident_person FOREIGN KEY (person_id) REFERENCES person (id),
    CONSTRAINT ck_incident_urgency CHECK (urgency IN ('ROUTINE', 'SAME_DAY', 'URGENT')),
    CONSTRAINT ck_incident_status CHECK (incident_status IN ('OPEN', 'IN_PROGRESS', 'CLOSED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE home_visit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    incident_id BIGINT NOT NULL,
    caregiver_username VARCHAR(100) NULL,
    window_start DATETIME(6) NOT NULL,
    window_end DATETIME(6) NOT NULL,
    visit_status VARCHAR(32) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_home_visit_incident FOREIGN KEY (incident_id) REFERENCES incident (id),
    CONSTRAINT ck_home_visit_status CHECK (visit_status IN ('REQUESTED', 'ASSIGNED', 'EN_ROUTE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_home_visit_window CHECK (window_end > window_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_home_visit_caregiver_status ON home_visit (caregiver_username, visit_status);

CREATE TABLE transfer (
    id BIGINT NOT NULL AUTO_INCREMENT,
    incident_id BIGINT NOT NULL,
    pickup_address VARCHAR(300) NOT NULL,
    destination_name VARCHAR(200) NOT NULL,
    destination_address VARCHAR(300) NOT NULL,
    vehicle_type VARCHAR(32) NOT NULL,
    unit_code VARCHAR(50) NULL,
    destination_confirmed BIT(1) NOT NULL,
    transfer_status VARCHAR(32) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_transfer_incident FOREIGN KEY (incident_id) REFERENCES incident (id),
    CONSTRAINT ck_transfer_vehicle CHECK (vehicle_type IN ('WHEELCHAIR', 'STRETCHER', 'WITH_NURSE')),
    CONSTRAINT ck_transfer_status CHECK (transfer_status IN ('REQUESTED', 'ACCEPTED', 'PICKED_UP', 'ARRIVED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
