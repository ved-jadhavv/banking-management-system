CREATE DATABASE IF NOT EXISTS banking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Hibernate creates the tables from the @Entity classes when spring.jpa.hibernate.ddl-auto=update.
-- Monetary columns are mapped as DECIMAL(19,2); foreign keys and unique constraints are declared in entities.
