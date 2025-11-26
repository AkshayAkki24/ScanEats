CREATE TABLE IF NOT EXISTS app_user (
    id IDENTITY PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    mobile VARCHAR(12) NOT NULL,
    email VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    age INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS login_otp (
    id IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    otp_code VARCHAR(10) NOT NULL,
    channel VARCHAR(10) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(user_id) REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS restaurant (
    id IDENTITY PRIMARY KEY,
    name VARCHAR(100),
    cuisine VARCHAR(100),
    rating DOUBLE,
    price INT,
    time INT,
    image VARCHAR(300)
);
