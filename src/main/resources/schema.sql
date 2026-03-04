CREATE TABLE IF NOT EXISTS student (
                                       id         BIGINT PRIMARY KEY,
                                       first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    status     VARCHAR(10)  NOT NULL,
    age        INTEGER      NOT NULL
    );