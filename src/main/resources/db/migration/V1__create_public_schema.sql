-- Schema global (public) com tenants
CREATE TABLE IF NOT EXISTS public.tenants (
    id UUID PRIMARY KEY,
    name VARCHAR(100),
    subdomain VARCHAR(50) UNIQUE,
    active BOOLEAN
);

-- Exemplos de schemas dos tenants
CREATE SCHEMA IF NOT EXISTS empresa1;
CREATE SCHEMA IF NOT EXISTS empresa2;
