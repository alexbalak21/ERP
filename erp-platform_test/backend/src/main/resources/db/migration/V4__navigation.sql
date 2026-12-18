CREATE TABLE meta_modules (
    id UUID PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    label VARCHAR(255),
    icon VARCHAR(100),
    display_order INTEGER NOT NULL DEFAULT 100,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE meta_functions (
    id UUID PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    label VARCHAR(255),
    object_id UUID NOT NULL REFERENCES meta_objects(id) ON DELETE CASCADE,
    module_id UUID REFERENCES meta_modules(id) ON DELETE SET NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE recent_functions (
    user_code VARCHAR(50) NOT NULL,
    function_code VARCHAR(50) NOT NULL,
    last_access TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (user_code, function_code)
);

CREATE TABLE favorite_functions (
    user_code VARCHAR(50) NOT NULL,
    function_code VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_code, function_code)
);

-- existing objects get a function and a module (from their menu group)
INSERT INTO meta_modules(id, code, label, display_order)
SELECT gen_random_uuid(), left(upper(regexp_replace(menu_group, '[^A-Za-z0-9]+', '_', 'g')), 20), menu_group, 100
FROM (SELECT DISTINCT menu_group FROM meta_objects WHERE menu_group IS NOT NULL) g
ON CONFLICT (code) DO NOTHING;

INSERT INTO meta_functions(id, code, label, object_id, module_id)
SELECT gen_random_uuid(), o.code, o.label, o.id,
       (SELECT m.id FROM meta_modules m WHERE m.code = left(upper(regexp_replace(o.menu_group, '[^A-Za-z0-9]+', '_', 'g')), 20))
FROM meta_objects o
ON CONFLICT (code) DO NOTHING;
