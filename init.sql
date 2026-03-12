-- PostgreSQL init script — creates all service databases
-- Runs automatically on first container start

CREATE DATABASE userdb;
CREATE DATABASE jobdb;
CREATE DATABASE applicationdb;
CREATE DATABASE notificationdb;
CREATE DATABASE recommendationdb;

-- Grant all privileges to the default user
GRANT ALL PRIVILEGES ON DATABASE userdb TO jobportal;
GRANT ALL PRIVILEGES ON DATABASE jobdb TO jobportal;
GRANT ALL PRIVILEGES ON DATABASE applicationdb TO jobportal;
GRANT ALL PRIVILEGES ON DATABASE notificationdb TO jobportal;
GRANT ALL PRIVILEGES ON DATABASE recommendationdb TO jobportal;
