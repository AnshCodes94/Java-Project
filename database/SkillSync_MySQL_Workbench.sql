DROP DATABASE IF EXISTS SkillSync;
CREATE DATABASE SkillSync;
USE SkillSync;

CREATE USER IF NOT EXISTS 'skillsync'@'localhost' IDENTIFIED BY 'skillsync123';
ALTER USER 'skillsync'@'localhost' IDENTIFIED BY 'skillsync123';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON SkillSync.* TO 'skillsync'@'localhost';

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NULL,
    college VARCHAR(100),
    bio VARCHAR(255),
    skill_level VARCHAR(20) NOT NULL DEFAULT 'Beginner',
    availability VARCHAR(30) NOT NULL DEFAULT 'Flexible',
    CONSTRAINT chk_users_email CHECK (email LIKE '%@%'),
    CONSTRAINT chk_users_level CHECK (skill_level IN ('Beginner','Intermediate','Advanced')),
    CONSTRAINT chk_users_avail CHECK (availability IN ('Flexible','Weekday evenings','Weekends'))
);

CREATE TABLE skills (
    skill_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE user_skills (
    user_skill_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    skill_id INT NOT NULL,
    skill_type VARCHAR(10) NOT NULL,
    CONSTRAINT uq_user_skill UNIQUE (user_id, skill_id, skill_type),
    CONSTRAINT chk_skill_type CHECK (skill_type IN ('teach','learn')),
    CONSTRAINT fk_user_skills_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
);

CREATE TABLE requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    requester_id INT NOT NULL,
    receiver_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT uq_request_pair UNIQUE (requester_id, receiver_id),
    CONSTRAINT chk_request_status CHECK (status IN ('pending','accepted','rejected')),
    CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_requests_receiver FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    skill_id INT NOT NULL,
    scheduled_at DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'upcoming',
    meeting_link VARCHAR(255),
    CONSTRAINT chk_session_status CHECK (status IN ('upcoming','completed','cancelled')),
    CONSTRAINT chk_meeting_link CHECK (meeting_link IS NULL OR meeting_link LIKE 'https://%'),
    CONSTRAINT fk_sessions_request FOREIGN KEY (request_id) REFERENCES requests(request_id) ON DELETE CASCADE,
    CONSTRAINT fk_sessions_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
);

CREATE TABLE reviews (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    reviewer_id INT NOT NULL,
    reviewee_id INT NOT NULL,
    rating INT NOT NULL,
    review_text VARCHAR(255),
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT uq_one_review_per_user UNIQUE (session_id, reviewer_id),
    CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_session FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_reviewee FOREIGN KEY (reviewee_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE learning_plans (
    plan_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_plans_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE milestones (
    milestone_id INT AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    milestone_text VARCHAR(255) NOT NULL,
    is_done BOOLEAN NOT NULL DEFAULT FALSE,
    step_no INT NOT NULL,
    CONSTRAINT uq_plan_step UNIQUE (plan_id, step_no),
    CONSTRAINT fk_milestones_plan FOREIGN KEY (plan_id) REFERENCES learning_plans(plan_id) ON DELETE CASCADE
);

CREATE TABLE messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    body VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_msg_not_self CHECK (sender_id <> receiver_id),
    CONSTRAINT chk_msg_not_empty CHECK (CHAR_LENGTH(TRIM(body)) > 0),
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    link VARCHAR(100) NOT NULL DEFAULT '/dashboard',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_users_college ON users(college);
CREATE INDEX idx_user_skills_skill_type ON user_skills(skill_id, skill_type);
CREATE INDEX idx_sessions_scheduled_at ON sessions(scheduled_at);
CREATE INDEX idx_messages_pair ON messages(sender_id, receiver_id, created_at);
CREATE INDEX idx_notifications_user ON notifications(user_id, is_read);

INSERT INTO users (user_id, name, email, password_hash, college, bio, skill_level, availability) VALUES
(1, 'Aarav Sharma', 'aarav@example.com', 'OxYP56RXIkzckqnWo498wQ==:5663HkeZ3VEuK/XGpiGb3do6oGz8+2jjWmtS07jTZ4w=', 'Chitkara University', 'Frontend developer interested in UI design.', 'Intermediate', 'Weekday evenings'),
(2, 'Diya Verma', 'diya@example.com', 'JLBIK1QBt88e7qcuZG/+Cw==:f97yGpziXveakMsQm3Oj5YEtVuwbpqcA24Xu3Ihgeoc=', 'Chitkara University', 'Learning web development and databases.', 'Beginner', 'Weekends'),
(3, 'Kabir Singh', 'kabir@example.com', 'Sx7tBQvlGyuSHIgu54LrlA==:OJccf3S+x0Q0PA6UFvaMnqkJooEgcDjKCSVdc07jOKo=', 'Chitkara University', 'Python and data science enthusiast.', 'Advanced', 'Flexible'),
(4, 'Meera Kapoor', 'meera@example.com', 'wAtaVeP8Iod3uTPlfVarSA==:/ii8aiaA7GsRp9W+OFKv+TZiRJXz8nLFan65KahJeX0=', 'Chitkara University', 'Graphic designer learning programming.', 'Intermediate', 'Weekends');

INSERT INTO skills (skill_id, name) VALUES
(1, 'HTML'),
(2, 'CSS'),
(3, 'Python'),
(4, 'SQL'),
(5, 'Graphic Design');

INSERT INTO user_skills (user_skill_id, user_id, skill_id, skill_type) VALUES
(1, 1, 1, 'teach'),
(2, 1, 2, 'teach'),
(3, 1, 4, 'learn'),
(4, 2, 1, 'learn'),
(5, 2, 4, 'learn'),
(6, 3, 3, 'teach'),
(7, 3, 4, 'teach'),
(8, 4, 5, 'teach'),
(9, 4, 2, 'learn');

INSERT INTO requests (request_id, requester_id, receiver_id, status, created_at) VALUES
(1, 2, 1, 'accepted', CURRENT_DATE),
(2, 1, 3, 'pending', CURRENT_DATE),
(3, 4, 1, 'accepted', CURRENT_DATE);

INSERT INTO sessions (session_id, request_id, skill_id, scheduled_at, status, meeting_link) VALUES
(1, 1, 1, DATE_ADD(NOW(), INTERVAL 2 DAY), 'upcoming', 'https://meet.jit.si/skillsync-demo-1'),
(2, 3, 2, DATE_SUB(NOW(), INTERVAL 2 DAY), 'completed', 'https://meet.jit.si/skillsync-demo-2');

INSERT INTO reviews (review_id, session_id, reviewer_id, reviewee_id, rating, review_text, created_at) VALUES
(1, 2, 4, 1, 5, 'Clear explanation and helpful guidance.', CURRENT_DATE),
(2, 2, 1, 4, 4, 'Good session and useful practice.', CURRENT_DATE);

INSERT INTO learning_plans (plan_id, user_id, title, created_at) VALUES
(1, 2, 'Learn Web Development', CURRENT_DATE),
(2, 4, 'Improve Programming Skills', CURRENT_DATE);

INSERT INTO milestones (milestone_id, plan_id, milestone_text, is_done, step_no) VALUES
(1, 1, 'Complete HTML basics', TRUE, 1),
(2, 1, 'Practice CSS layouts', FALSE, 2),
(3, 1, 'Build a simple webpage', FALSE, 3),
(4, 2, 'Learn Python fundamentals', FALSE, 1);

INSERT INTO messages (message_id, sender_id, receiver_id, body) VALUES
(1, 2, 1, 'Hi, can we schedule an HTML learning session?'),
(2, 1, 2, 'Sure! I am available this weekend.');

INSERT INTO notifications (notification_id, user_id, message, link, is_read) VALUES
(1, 1, 'Diya sent you a connection request', '/connections', FALSE),
(2, 2, 'Your HTML learning session is scheduled', '/sessions', FALSE),
(3, 4, 'Your review was submitted successfully', '/reviews', TRUE);

DELIMITER $$

CREATE FUNCTION fn_avg_rating(p_user_id INT)
RETURNS DECIMAL(3,1)
READS SQL DATA
BEGIN
    DECLARE v_rating DECIMAL(3,1);
    SELECT ROUND(AVG(rating), 1)
      INTO v_rating
      FROM reviews
     WHERE reviewee_id = p_user_id;
    RETURN v_rating;
END$$

CREATE FUNCTION fn_sessions_completed(p_user_id INT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE v_count INT;
    SELECT COUNT(*)
      INTO v_count
      FROM sessions s
      JOIN requests r ON r.request_id = s.request_id
     WHERE s.status = 'completed'
       AND (r.requester_id = p_user_id OR r.receiver_id = p_user_id);
    RETURN v_count;
END$$

CREATE TRIGGER trg_users_bi
BEFORE INSERT ON users
FOR EACH ROW
BEGIN
    SET NEW.email = LOWER(TRIM(NEW.email));
END$$

CREATE TRIGGER trg_requests_bi
BEFORE INSERT ON requests
FOR EACH ROW
BEGIN
    IF NEW.requester_id = NEW.receiver_id THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'A user cannot send a request to themselves';
    END IF;

    IF EXISTS (
        SELECT 1 FROM requests
        WHERE (requester_id = NEW.requester_id AND receiver_id = NEW.receiver_id)
           OR (requester_id = NEW.receiver_id AND receiver_id = NEW.requester_id)
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'A request between these two users already exists';
    END IF;
END$$

CREATE TRIGGER trg_sessions_bi
BEFORE INSERT ON sessions
FOR EACH ROW
BEGIN
    DECLARE v_status VARCHAR(20);

    SELECT status INTO v_status
      FROM requests
     WHERE request_id = NEW.request_id;

    IF v_status IS NULL OR v_status <> 'accepted' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Sessions can only be scheduled for accepted connections';
    END IF;

    IF NEW.meeting_link IS NULL THEN
        SET NEW.meeting_link = CONCAT(
            'https://meet.jit.si/SkillSync-',
            REPLACE(UUID(), '-', '')
        );
    END IF;
END$$

CREATE TRIGGER trg_reviews_bi
BEFORE INSERT ON reviews
FOR EACH ROW
BEGIN
    DECLARE v_requester INT;
    DECLARE v_receiver INT;
    DECLARE v_status VARCHAR(20);

    SELECT r.requester_id, r.receiver_id, s.status
      INTO v_requester, v_receiver, v_status
      FROM sessions s
      JOIN requests r ON r.request_id = s.request_id
     WHERE s.session_id = NEW.session_id;

    IF v_status IS NULL OR v_status <> 'completed' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Only completed sessions can be reviewed';
    END IF;

    IF NOT (
        (NEW.reviewer_id = v_requester AND NEW.reviewee_id = v_receiver)
        OR
        (NEW.reviewer_id = v_receiver AND NEW.reviewee_id = v_requester)
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Reviewer and reviewee must be the two users of the session';
    END IF;
END$$

CREATE TRIGGER trg_requests_ai
AFTER INSERT ON requests
FOR EACH ROW
BEGIN
    INSERT INTO notifications (user_id, message, link)
    SELECT NEW.receiver_id, CONCAT(name, ' sent you a connection request'), '/connections'
      FROM users
     WHERE user_id = NEW.requester_id;
END$$

CREATE TRIGGER trg_requests_au
AFTER UPDATE ON requests
FOR EACH ROW
BEGIN
    IF OLD.status = 'pending' AND NEW.status IN ('accepted','rejected') THEN
        INSERT INTO notifications (user_id, message, link)
        SELECT NEW.requester_id,
               CONCAT(name, IF(NEW.status = 'accepted', ' accepted', ' declined'), ' your request'),
               '/connections'
          FROM users
         WHERE user_id = NEW.receiver_id;
    END IF;
END$$

CREATE TRIGGER trg_sessions_ai
AFTER INSERT ON sessions
FOR EACH ROW
BEGIN
    INSERT INTO notifications (user_id, message, link)
    SELECT u.user_id,
           CONCAT(
               'New session: ',
               (SELECT name FROM skills WHERE skill_id = NEW.skill_id),
               ' on ',
               DATE_FORMAT(NEW.scheduled_at, '%d %b, %H:%i')
           ),
           '/sessions'
      FROM requests r
      JOIN users u ON u.user_id IN (r.requester_id, r.receiver_id)
     WHERE r.request_id = NEW.request_id;
END$$

DELIMITER ;

CREATE OR REPLACE VIEW v_user_profiles AS
SELECT
    u.user_id, u.name, u.college, u.bio, u.skill_level, u.availability,
    fn_avg_rating(u.user_id) AS rating_avg,
    fn_sessions_completed(u.user_id) AS sessions_completed,
    COALESCE(GROUP_CONCAT(DISTINCT CASE WHEN us.skill_type = 'teach' THEN sk.name END
             ORDER BY sk.name SEPARATOR ', '), 'None') AS teach_skills,
    COALESCE(GROUP_CONCAT(DISTINCT CASE WHEN us.skill_type = 'learn' THEN sk.name END
             ORDER BY sk.name SEPARATOR ', '), 'None') AS learn_skills
FROM users u
LEFT JOIN user_skills us ON us.user_id = u.user_id
LEFT JOIN skills sk ON sk.skill_id = us.skill_id
GROUP BY u.user_id, u.name, u.college, u.bio, u.skill_level, u.availability;

CREATE OR REPLACE VIEW v_session_details AS
SELECT
    s.session_id, s.request_id, s.scheduled_at, s.status,
    s.skill_id, sk.name AS skill_name,
    r.requester_id, req.name AS requester_name,
    r.receiver_id, rec.name AS receiver_name,
    s.meeting_link
FROM sessions s
JOIN skills sk ON sk.skill_id = s.skill_id
JOIN requests r ON r.request_id = s.request_id
JOIN users req ON req.user_id = r.requester_id
JOIN users rec ON rec.user_id = r.receiver_id;

CREATE OR REPLACE VIEW v_skill_matches AS
SELECT
    want.user_id AS learner_id,
    give.user_id AS teacher_id,
    sk.skill_id,
    sk.name AS skill_name
FROM user_skills want
JOIN user_skills give
  ON give.skill_id = want.skill_id
 AND give.skill_type = 'teach'
 AND give.user_id <> want.user_id
JOIN skills sk ON sk.skill_id = want.skill_id
WHERE want.skill_type = 'learn';

CREATE OR REPLACE VIEW v_mutual_matches AS
SELECT DISTINCT a.learner_id AS user_a, a.teacher_id AS user_b
FROM v_skill_matches a
JOIN v_skill_matches b
  ON b.learner_id = a.teacher_id
 AND b.teacher_id = a.learner_id;

CREATE OR REPLACE VIEW v_leaderboard AS
SELECT
    p.user_id,
    p.name,
    p.college,
    p.rating_avg,
    p.sessions_completed,
    1 + (
        SELECT COUNT(*)
        FROM v_user_profiles AS other_user
        WHERE other_user.rating_avg IS NOT NULL
          AND (
                p.rating_avg IS NULL
                OR other_user.rating_avg > p.rating_avg
                OR (
                    other_user.rating_avg = p.rating_avg
                    AND other_user.sessions_completed > p.sessions_completed
                )
          )
    ) AS rank_no
FROM v_user_profiles AS p
WHERE p.sessions_completed > 0 OR p.rating_avg IS NOT NULL;

DELIMITER $$

CREATE PROCEDURE rpc_add_skill(
    IN p_user_id INT,
    IN p_skill_name VARCHAR(100),
    IN p_type VARCHAR(10)
)
BEGIN
    DECLARE v_skill_id INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT skill_id INTO v_skill_id
      FROM skills
     WHERE LOWER(name) = LOWER(TRIM(p_skill_name))
     LIMIT 1;

    IF v_skill_id IS NULL THEN
        INSERT INTO skills(name) VALUES (TRIM(p_skill_name));
        SET v_skill_id = LAST_INSERT_ID();
    END IF;

    INSERT IGNORE INTO user_skills(user_id, skill_id, skill_type)
    VALUES (p_user_id, v_skill_id, p_type);

    COMMIT;
END$$

CREATE PROCEDURE rpc_remove_skill(IN p_user_id INT, IN p_user_skill_id INT)
BEGIN
    DELETE FROM user_skills
     WHERE user_skill_id = p_user_skill_id AND user_id = p_user_id;
END$$

CREATE PROCEDURE rpc_send_request(IN p_user_id INT, IN p_receiver_id INT)
BEGIN
    INSERT INTO requests(requester_id, receiver_id)
    VALUES (p_user_id, p_receiver_id);
END$$

CREATE PROCEDURE rpc_respond_request(
    IN p_user_id INT,
    IN p_request_id INT,
    IN p_accept BOOLEAN
)
BEGIN
    UPDATE requests
       SET status = IF(p_accept, 'accepted', 'rejected')
     WHERE request_id = p_request_id
       AND receiver_id = p_user_id
       AND status = 'pending';

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Request not found or already answered';
    END IF;
END$$

CREATE PROCEDURE rpc_cancel_request(IN p_user_id INT, IN p_request_id INT)
BEGIN
    DELETE FROM requests
     WHERE request_id = p_request_id
       AND requester_id = p_user_id
       AND status = 'pending';

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Only your own pending requests can be cancelled';
    END IF;
END$$

CREATE PROCEDURE rpc_schedule_session(
    IN p_user_id INT,
    IN p_request_id INT,
    IN p_skill_id INT,
    IN p_when DATETIME
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM requests
         WHERE request_id = p_request_id
           AND status = 'accepted'
           AND p_user_id IN (requester_id, receiver_id)
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'You are not connected with this person yet';
    END IF;

    INSERT INTO sessions(request_id, skill_id, scheduled_at)
    VALUES (p_request_id, p_skill_id, p_when);
END$$

CREATE PROCEDURE rpc_complete_session(IN p_user_id INT, IN p_session_id INT)
BEGIN
    UPDATE sessions s
    JOIN requests r ON r.request_id = s.request_id
       SET s.status = 'completed'
     WHERE s.session_id = p_session_id
       AND p_user_id IN (r.requester_id, r.receiver_id)
       AND s.status = 'upcoming';

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Session not found or not upcoming';
    END IF;
END$$

CREATE PROCEDURE rpc_cancel_session(IN p_user_id INT, IN p_session_id INT)
BEGIN
    UPDATE sessions s
    JOIN requests r ON r.request_id = s.request_id
       SET s.status = 'cancelled'
     WHERE s.session_id = p_session_id
       AND p_user_id IN (r.requester_id, r.receiver_id)
       AND s.status = 'upcoming';

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Session not found or not upcoming';
    END IF;
END$$

CREATE PROCEDURE rpc_submit_review(
    IN p_reviewer_id INT,
    IN p_session_id INT,
    IN p_reviewee_id INT,
    IN p_rating INT,
    IN p_text VARCHAR(255)
)
BEGIN
    INSERT INTO reviews(session_id, reviewer_id, reviewee_id, rating, review_text)
    VALUES (p_session_id, p_reviewer_id, p_reviewee_id, p_rating, p_text);
END$$

CREATE PROCEDURE rpc_add_milestone(IN p_user_id INT, IN p_text VARCHAR(255))
BEGIN
    DECLARE v_plan INT;

    SELECT plan_id INTO v_plan
      FROM learning_plans
     WHERE user_id = p_user_id
     ORDER BY plan_id
     LIMIT 1;

    IF v_plan IS NULL THEN
        INSERT INTO learning_plans(user_id, title)
        VALUES (p_user_id, 'My learning plan');
        SET v_plan = LAST_INSERT_ID();
    END IF;

    INSERT INTO milestones(plan_id, milestone_text, step_no)
    SELECT v_plan, TRIM(p_text), COALESCE(MAX(step_no), 0) + 1
      FROM milestones
     WHERE plan_id = v_plan;
END$$

CREATE PROCEDURE rpc_toggle_milestone(IN p_user_id INT, IN p_milestone_id INT)
BEGIN
    UPDATE milestones m
    JOIN learning_plans p ON p.plan_id = m.plan_id
       SET m.is_done = NOT m.is_done
     WHERE m.milestone_id = p_milestone_id
       AND p.user_id = p_user_id;
END$$

CREATE PROCEDURE rpc_remove_milestone(IN p_user_id INT, IN p_milestone_id INT)
BEGIN
    DELETE m FROM milestones m
    JOIN learning_plans p ON p.plan_id = m.plan_id
     WHERE m.milestone_id = p_milestone_id
       AND p.user_id = p_user_id;
END$$

CREATE PROCEDURE rpc_send_message(
    IN p_sender_id INT,
    IN p_receiver_id INT,
    IN p_body VARCHAR(500)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM requests
         WHERE status = 'accepted'
           AND (
                (requester_id = p_sender_id AND receiver_id = p_receiver_id)
                OR
                (requester_id = p_receiver_id AND receiver_id = p_sender_id)
           )
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'You can only message accepted connections';
    END IF;

    INSERT INTO messages(sender_id, receiver_id, body)
    VALUES (p_sender_id, p_receiver_id, LEFT(TRIM(p_body), 500));
END$$

CREATE PROCEDURE rpc_mark_notifications_read(IN p_user_id INT)
BEGIN
    UPDATE notifications
       SET is_read = TRUE
     WHERE user_id = p_user_id AND is_read = FALSE;
END$$

CREATE PROCEDURE sp_cancel_missed_sessions(OUT p_cancelled INT)
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_session_id INT;
    DECLARE v_request_id INT;
    DECLARE cur_missed CURSOR FOR
        SELECT session_id, request_id
          FROM sessions
         WHERE status = 'upcoming'
           AND scheduled_at < NOW() - INTERVAL 1 DAY;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    SET p_cancelled = 0;

    OPEN cur_missed;
    read_loop: LOOP
        FETCH cur_missed INTO v_session_id, v_request_id;
        IF v_done = 1 THEN
            LEAVE read_loop;
        END IF;

        UPDATE sessions SET status = 'cancelled' WHERE session_id = v_session_id;

        INSERT INTO notifications (user_id, message, link)
        SELECT u.user_id, 'A session was cancelled because it was never completed', '/sessions'
          FROM requests r
          JOIN users u ON u.user_id IN (r.requester_id, r.receiver_id)
         WHERE r.request_id = v_request_id;

        SET p_cancelled = p_cancelled + 1;
    END LOOP;
    CLOSE cur_missed;
END$$

DELIMITER ;
