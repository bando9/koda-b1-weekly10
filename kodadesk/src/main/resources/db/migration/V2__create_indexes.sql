CREATE INDEX idx_user_roles_role_id
    ON user_roles (role_id);

CREATE INDEX idx_support_team_members_team_id
    ON support_team_members (support_team_id);

CREATE INDEX idx_support_team_members_user_id
    ON support_team_members (user_id);

CREATE INDEX idx_support_team_members_team_active
    ON support_team_members (support_team_id, is_active);

CREATE INDEX idx_categories_support_team_id
    ON categories (support_team_id);

CREATE INDEX idx_categories_is_active
    ON categories (is_active);

CREATE INDEX idx_tickets_requester_id
    ON tickets (requester_id);

CREATE INDEX idx_tickets_category_id
    ON tickets (category_id);

CREATE INDEX idx_tickets_support_team_id
    ON tickets (support_team_id);

CREATE INDEX idx_tickets_assignee_id
    ON tickets (assignee_id);

CREATE INDEX idx_tickets_status
    ON tickets (status);

CREATE INDEX idx_tickets_priority
    ON tickets (priority);

CREATE INDEX idx_tickets_ticket_type
    ON tickets (ticket_type);

CREATE INDEX idx_tickets_created_at
    ON tickets (created_at DESC);

CREATE INDEX idx_tickets_team_status_created
    ON tickets (support_team_id, status, created_at DESC);

CREATE INDEX idx_ticket_comments_ticket_id
    ON ticket_comments (ticket_id, created_at ASC);

CREATE INDEX idx_ticket_comments_author_id
    ON ticket_comments (author_id);

CREATE INDEX idx_ticket_attachments_ticket_id
    ON ticket_attachments (ticket_id);

CREATE INDEX idx_ticket_attachments_comment_id
    ON ticket_attachments (comment_id);

CREATE INDEX idx_ticket_attachments_uploaded_by
    ON ticket_attachments (uploaded_by);

CREATE INDEX idx_ticket_histories_ticket_id
    ON ticket_histories (ticket_id, created_at ASC);

CREATE INDEX idx_ticket_histories_actor_id
    ON ticket_histories (actor_id);
