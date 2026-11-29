-- Secure messaging: patient <-> professional chat (one conversation per pair of users).
-- Run once:  mysql -u root -p < docs/migration-messaging.sql
-- NOTE: this drops the older appointment-threaded `messages` table (it only held demo rows) and recreates it.
USE healthdb;

-- Old appointment-threaded table (demo rows only) is replaced.
DROP TABLE IF EXISTS messages;

CREATE TABLE messages (
  message_id    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  sender_id     INT UNSIGNED  NOT NULL,
  recipient_id  INT UNSIGNED  NOT NULL,
  body          VARCHAR(1000) NOT NULL,
  sent_at       DATETIME      NOT NULL,
  read_at       DATETIME      NULL,
  CONSTRAINT fk_msg_sender    FOREIGN KEY (sender_id)    REFERENCES users(user_id),
  CONSTRAINT fk_msg_recipient FOREIGN KEY (recipient_id) REFERENCES users(user_id),
  -- unread counts and "mark as read" for one recipient
  INDEX idx_msg_recipient_read (recipient_id, read_at),
  -- one direction of a conversation, in time order
  INDEX idx_msg_pair_time (sender_id, recipient_id, sent_at)
) ENGINE=InnoDB;
