CREATE TABLE meta_scripts (
    id UUID PRIMARY KEY,
    code VARCHAR(100) UNIQUE NOT NULL,
    label VARCHAR(255),
    source_code TEXT NOT NULL DEFAULT '',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE meta_object_scripts (
    id UUID PRIMARY KEY,
    object_id UUID NOT NULL REFERENCES meta_objects(id) ON DELETE CASCADE,
    event VARCHAR(50) NOT NULL,
    script_id UUID NOT NULL REFERENCES meta_scripts(id) ON DELETE CASCADE,
    execution_order INTEGER NOT NULL DEFAULT 10,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE meta_script_history (
    id UUID PRIMARY KEY,
    script_code VARCHAR(100),
    object_code VARCHAR(100),
    event VARCHAR(50),
    executed_at TIMESTAMP NOT NULL DEFAULT now(),
    duration_ms BIGINT,
    status VARCHAR(20),
    error_message TEXT
);
