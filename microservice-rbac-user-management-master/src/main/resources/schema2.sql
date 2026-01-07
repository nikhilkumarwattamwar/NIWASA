-- Drop existing tables in correct order
DROP VIEW IF EXISTS enabled_users;

DROP TABLE IF EXISTS contacts CASCADE;
DROP TABLE IF EXISTS addresses CASCADE;

DROP TABLE IF EXISTS permissions_roles CASCADE;
DROP TABLE IF EXISTS users_roles CASCADE;

DROP TABLE IF EXISTS permissions CASCADE;
DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Roles table
CREATE TABLE roles (
  id BIGSERIAL PRIMARY KEY,
  role VARCHAR(80) NOT NULL UNIQUE
);

-- Permissions table
CREATE TABLE permissions (
  id BIGSERIAL PRIMARY KEY,
  permission VARCHAR(80) NOT NULL UNIQUE,
  enabled BOOLEAN DEFAULT TRUE,
  note VARCHAR(255) DEFAULT NULL
);

-- Role-Permission mapping
CREATE TABLE permissions_roles (
  permission_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (permission_id, role_id),
  FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Users table
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  name VARCHAR(100) DEFAULT NULL,
  surname VARCHAR(100) DEFAULT NULL,
  gender SMALLINT DEFAULT NULL,
  birth_date DATE DEFAULT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  creation_dt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_dt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  login_dt TIMESTAMP NULL,
  note VARCHAR(255) DEFAULT NULL,
  secured BOOLEAN DEFAULT FALSE
);

-- User-Role mapping
CREATE TABLE users_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Contacts table
CREATE TABLE contacts (
  user_id BIGINT NOT NULL PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone VARCHAR(20) DEFAULT NULL,
  skype VARCHAR(255) DEFAULT NULL,
  facebook VARCHAR(255) DEFAULT NULL,
  linkedin VARCHAR(255) DEFAULT NULL,
  website VARCHAR(255) DEFAULT NULL,
  note VARCHAR(255) DEFAULT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Addresses table
CREATE TABLE addresses (
  user_id BIGINT NOT NULL PRIMARY KEY,
  address VARCHAR(255) DEFAULT NULL,
  address2 VARCHAR(255) DEFAULT NULL,
  city VARCHAR(50) DEFAULT NULL,
  country VARCHAR(50) DEFAULT NULL,
  zip_code VARCHAR(20) DEFAULT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- View for enabled users
CREATE OR REPLACE VIEW enabled_users AS
SELECT u.username,
       c.email,
       c.phone,
       u.creation_dt,
       u.updated_dt,
       u.login_dt,
       u.secured
FROM users u
INNER JOIN contacts c ON c.user_id = u.id
WHERE u.enabled IS TRUE;
