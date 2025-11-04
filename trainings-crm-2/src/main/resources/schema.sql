CREATE TABLE IF NOT EXISTS training_type (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS app_user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS trainee (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_of_birth DATE,
    address VARCHAR(255),
    user_id INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS trainer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    training_type_id INT,
    user_id INT NOT NULL,
    FOREIGN KEY (training_type_id) REFERENCES training_type(id),
    FOREIGN KEY (user_id) REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS trainee_trainer (
    trainee_id INT NOT NULL,
    trainer_id INT NOT NULL,
    PRIMARY KEY (trainee_id, trainer_id),
    FOREIGN KEY (trainee_id) REFERENCES trainee(id) ON DELETE CASCADE,
    FOREIGN KEY (trainer_id) REFERENCES trainer(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS training (
    id INT AUTO_INCREMENT PRIMARY KEY,
    trainee_id INT,
    trainer_id INT,
    name VARCHAR(255) NOT NULL UNIQUE,
    training_type_id INT NOT NULL,
    start_date DATETIME NOT NULL,
    duration INT NOT NULL,
    FOREIGN KEY (trainee_id) REFERENCES trainee(id) ON DELETE CASCADE,
    FOREIGN KEY (trainer_id) REFERENCES trainer(id) ON DELETE CASCADE,
    FOREIGN KEY (training_type_id) REFERENCES training_type(id) ON DELETE CASCADE
);
