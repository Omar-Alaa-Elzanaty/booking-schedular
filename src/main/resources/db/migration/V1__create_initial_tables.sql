CREATE TABLE users (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'USER',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE sessions (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    title VARCHAR(255),
    description TEXT,
    host_id UUID NOT NULL,
    start_time TIMESTAMP WITH TIME ZONE,
    end_time TIMESTAMP WITH TIME ZONE,
    total_capacity INTEGER NOT NULL DEFAULT 0,
    confirmed_count INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_sessions_host FOREIGN KEY (host_id) REFERENCES users (id)
);

CREATE TABLE booking (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    session_id UUID NOT NULL,
    attendee_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED',
    booked_at TIMESTAMP WITH TIME ZONE NOT NULL,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_booking_session FOREIGN KEY (session_id) REFERENCES sessions (id),
    CONSTRAINT fk_booking_attendee FOREIGN KEY (attendee_id) REFERENCES users (id)
);