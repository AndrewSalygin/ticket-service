ALTER TABLE tickets
    ADD CONSTRAINT chk_ticket_status
        CHECK (status IN ('NEW','IN_PROGRESS','DONE','CLOSED'));

ALTER TABLE tickets
    ADD CONSTRAINT chk_ticket_priority
        CHECK (priority IN ('LOW','MEDIUM','HIGH'));

ALTER TABLE tickets
    ADD CONSTRAINT fk_ticket_author
        FOREIGN KEY (author_id) REFERENCES users(id);

ALTER TABLE tickets
    ADD CONSTRAINT fk_ticket_assignee
        FOREIGN KEY (assignee_id) REFERENCES users(id);

ALTER TABLE tickets
    ADD CONSTRAINT chk_ticket_version
        CHECK (version >= 0);

ALTER TABLE tickets
    ADD CONSTRAINT chk_ticket_dates
        CHECK (updated_at IS NULL OR updated_at >= created_at);

ALTER TABLE comments
    ALTER COLUMN ticket_id SET NOT NULL,
ALTER COLUMN author_id SET NOT NULL,
    ALTER COLUMN text SET NOT NULL;

ALTER TABLE comments
    ADD CONSTRAINT fk_comment_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE;

ALTER TABLE comments
    ADD CONSTRAINT fk_comment_author
        FOREIGN KEY (author_id) REFERENCES users(id);

ALTER TABLE ticket_history
    ALTER COLUMN ticket_id SET NOT NULL,
ALTER COLUMN action SET NOT NULL;

ALTER TABLE ticket_history
    ADD CONSTRAINT fk_history_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE;

ALTER TABLE notifications
    ALTER COLUMN user_id SET NOT NULL,
ALTER COLUMN message SET NOT NULL;

ALTER TABLE notifications
    ADD CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE users
    ADD CONSTRAINT chk_role
        CHECK (role IN ('USER','ADMIN'));
