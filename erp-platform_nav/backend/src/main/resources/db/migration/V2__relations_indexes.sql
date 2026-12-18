CREATE TABLE meta_relations (
    id UUID PRIMARY KEY,
    source_table_id UUID NOT NULL REFERENCES meta_tables(id) ON DELETE CASCADE,
    source_field_id UUID NOT NULL REFERENCES meta_fields(id) ON DELETE CASCADE,
    target_table_id UUID NOT NULL REFERENCES meta_tables(id) ON DELETE CASCADE,
    target_field_id UUID NOT NULL REFERENCES meta_fields(id) ON DELETE CASCADE,
    relation_type VARCHAR(30) NOT NULL DEFAULT 'MANY_TO_ONE',
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE meta_indexes (
    id UUID PRIMARY KEY,
    table_id UUID NOT NULL REFERENCES meta_tables(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    unique_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (name)
);

CREATE TABLE meta_index_fields (
    id UUID PRIMARY KEY,
    index_id UUID NOT NULL REFERENCES meta_indexes(id) ON DELETE CASCADE,
    field_id UUID NOT NULL REFERENCES meta_fields(id) ON DELETE CASCADE,
    sequence_order INTEGER NOT NULL
);
