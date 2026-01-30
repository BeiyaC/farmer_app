-- Database setup script for Farmer Management Application
-- Run this script in PostgreSQL before deploying the application

CREATE DATABASE farmersdb;

CREATE TYPE location_type AS ENUM (
    'GRENOBLE',
    'TENCIN',
    'GONCELIN',
    'CROLLES',
    'VOIRON',
    'PONTCHARRA'
    );

CREATE TABLE IF NOT EXISTS farmers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location location_type NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_farmer_name ON farmers(name);

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);