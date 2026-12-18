CREATE TABLE meta_tables (
    id UUID PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    label VARCHAR(255),
    description TEXT,
    publication_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE meta_fields (
    id UUID PRIMARY KEY,
    table_id UUID NOT NULL REFERENCES meta_tables(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    label VARCHAR(255),
    field_type VARCHAR(20) NOT NULL,
    field_length INTEGER,
    mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    seq BIGINT GENERATED ALWAYS AS IDENTITY,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (table_id, code)
);

CREATE TABLE meta_objects (
    id UUID PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    label VARCHAR(255),
    table_id UUID NOT NULL REFERENCES meta_tables(id) ON DELETE CASCADE,
    menu_group VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE meta_publications (
    id UUID PRIMARY KEY,
    table_id UUID,
    publication_date TIMESTAMP NOT NULL DEFAULT now(),
    publication_status VARCHAR(20),
    publication_log TEXT
);
