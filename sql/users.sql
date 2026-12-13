CREATE TABLE IF NOT EXISTS Users (
    UserID   INTEGER PRIMARY KEY AUTOINCREMENT,
    Username TEXT NOT NULL UNIQUE,
    Password TEXT NOT NULL,
    Status   TEXT NOT NULL DEFAULT 'user'
);

INSERT OR IGNORE INTO Users (Username, Password, Status)
VALUES ('admin', '123456', 'admin');
INSERT OR IGNORE INTO Users (Username, Password, Status)
VALUES ('ivan', '123456', 'user');
