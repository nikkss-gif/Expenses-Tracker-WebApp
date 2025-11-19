-- -----------------------------------------------------
-- Clean, Fixed, and Updated SQL Schema for expenses_tracker
-- -----------------------------------------------------

DROP DATABASE IF EXISTS expenses_tracker;
CREATE DATABASE expenses_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE expenses_tracker;

-- -----------------------------------------------------
-- Table: category
-- -----------------------------------------------------
CREATE TABLE category (
  id INT(11) NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- Insert default categories
INSERT INTO category(name) VALUES
('Food'),
('Shopping'),
('Travel'),
('Entertainment'),
('Bills'),
('Health'),
('Other');

-- -----------------------------------------------------
-- Table: client
-- -----------------------------------------------------
CREATE TABLE client (
  id INT(11) NOT NULL AUTO_INCREMENT,
  email VARCHAR(255),
  first_name VARCHAR(255),
  last_name VARCHAR(255),
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Table: expense
-- -----------------------------------------------------
CREATE TABLE expense (
  id INT(11) NOT NULL AUTO_INCREMENT,
  amount INT(11),
  date_time VARCHAR(255),
  description VARCHAR(400),
  category_id INT(11),
  client_id INT(11),
  PRIMARY KEY (id),

  CONSTRAINT fk_expense_category
    FOREIGN KEY (category_id)
    REFERENCES category(id)
    ON DELETE SET NULL ON UPDATE CASCADE,

  CONSTRAINT fk_expense_client
    FOREIGN KEY (client_id)
    REFERENCES client(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Table: role
-- -----------------------------------------------------
CREATE TABLE role (
  id INT(11) NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Table: user
-- -----------------------------------------------------
CREATE TABLE user (
  id INT(11) NOT NULL AUTO_INCREMENT,
  password VARCHAR(255),
  user_name VARCHAR(255),
  client_id INT(11),
  enabled BIT(1),
  PRIMARY KEY (id),

  UNIQUE KEY unique_client (client_id),

  CONSTRAINT fk_user_client
    FOREIGN KEY (client_id)
    REFERENCES client(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Table: users_roles
-- -----------------------------------------------------
CREATE TABLE users_roles (
  user_id INT(11) NOT NULL,
  role_id INT(11) NOT NULL,

  CONSTRAINT fk_ur_user
    FOREIGN KEY (user_id)
    REFERENCES user(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_ur_role
    FOREIGN KEY (role_id)
    REFERENCES role(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

