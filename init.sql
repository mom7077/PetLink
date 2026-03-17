CREATE DATABASE IF NOT EXISTS petlink DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE petlink;

CREATE TABLE pairs (
    id         VARCHAR(8)  PRIMARY KEY,
    user_a_id  VARCHAR(36) NOT NULL,
    user_b_id  VARCHAR(36) NULL,
    created_at DATETIME    DEFAULT CURRENT_TIMESTAMP,
    paired_at  DATETIME    NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE emotion_records (
    id         BIGINT      AUTO_INCREMENT PRIMARY KEY,
    pair_id    VARCHAR(8)  NOT NULL,
    user_id    VARCHAR(36) NOT NULL,
    emotion    VARCHAR(20) NOT NULL,
    note       VARCHAR(30) NULL,
    created_at DATETIME    DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_pair_user (pair_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
