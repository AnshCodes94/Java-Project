# SkillSync — Console-Based Skill Exchange Platform

A pure **Java + MySQL (JDBC)** console application where students can teach and learn
skills from each other: find skill matches, send connection requests, schedule learning
sessions, submit reviews, track learning plans, chat with connections, and climb a
rating-based leaderboard.

**No frameworks. No React. No HTTP server.** Everything runs in the VS Code terminal.

---

## 1. Tech Stack

| Component  | Technology                                   |
|------------|----------------------------------------------|
| Language   | Java (JDK 17+, plain `javac`/`java`)           |
| Database   | MySQL 8.x                                    |
| DB access  | JDBC (`mysql-connector-j` jar in `lib/`)     |
| UI         | Console (`Scanner` + `System.out.printf`)    |
| Build/run  | `run.bat` (compiles and launches)            |

## 2. Project Structure

```
Java Project/
├── run.bat                        # one-click compile + run
├── README.md                      # setup + full project analysis
├── EXPLANATION.md                 # Hinglish study guide + viva Q&A
├── CODE_EXPLANATION.md            # Hinglish method-by-method code walkthrough
├── lib/
│   └── mysql-connector-j-26.10.0.jar   # MySQL JDBC driver
├── database/
│   ├── SkillSync_MySQL_Workbench.sql   # full schema + seed data + DB logic
│   └── SkillSync_MySQL_ER_Diagram.png  # ER diagram of the schema
├── src/
│   ├── App.java                   # main class: menus, input/output, flow
│   └── com/
│       ├── model/                 # 10 POJOs — one per table
│       │   ├── User.java          # users
│       │   ├── Skill.java         # skills
│       │   ├── UserSkill.java     # user_skills (teach/learn links)
│       │   ├── ConnectionRequest.java  # requests
│       │   ├── Session.java       # sessions
│       │   ├── Review.java        # reviews
│       │   ├── LearningPlan.java  # learning_plans
│       │   ├── Milestone.java     # milestones
│       │   ├── Message.java       # messages
│       │   └── Notification.java  # notifications
│       └── dao/                   # 9 DAO classes — all SQL lives here
│           ├── GenericDao.java    # showTable(any table), performTransaction()
│           ├── UserDao.java       # users CRUD + profile/leaderboard views
│           ├── SkillDao.java      # skills, user_skills, match views
│           ├── RequestDao.java    # connection requests (rpc_* procedures)
│           ├── SessionDao.java    # scheduling/completing sessions
│           ├── ReviewDao.java     # submitting/viewing reviews
│           ├── LearningPlanDao.java  # plans + milestones
│           ├── MessageDao.java    # chat between accepted connections
│           └── NotificationDao.java  # notifications + mark-read
└── bin/                           # compiled .class output
```

## 3. Architecture (3 Layers)

```
User (terminal)
   │  Scanner input / println output
   ▼
App.java                ← presentation layer: menus, prompts, simple loops
   │  method calls
   ▼
DAO classes (com.dao)   ← data layer: PreparedStatement / CallableStatement
   │  JDBC
   ▼
MySQL (SkillSync DB)    ← tables + views + functions + triggers + procedures
   ▲
   └── Model classes (com.model) carry rows as plain Java objects (POJOs)
```

- **App.java** never writes SQL. It only takes input, calls a DAO method, prints results.
- **DAOs** never take input. Each DAO receives one shared `Connection` in its constructor.
- **Business rules live in the database** (triggers + procedures), so the Java code stays thin.

## 4. Database Design

Schema file: `database/SkillSync_MySQL_Workbench.sql`

### 4.1 Tables (10)

| Table            | Purpose                                    | Key relations |
|------------------|--------------------------------------------|---------------|
| `users`          | student profiles                           | — |
| `skills`         | skill catalog (unique names)               | — |
| `user_skills`    | who teaches / wants to learn what          | FK → users, skills (CASCADE) |
| `requests`       | connection requests (pending/accepted/rejected) | FK → users (requester, receiver) |
| `sessions`       | scheduled learning meetings                | FK → requests, skills |
| `reviews`        | 1–5 star ratings after completed sessions  | FK → sessions, users |
| `learning_plans` | a user's plan title                        | FK → users |
| `milestones`     | ordered steps of a plan, done/not-done     | FK → learning_plans |
| `messages`       | chat between accepted connections          | FK → users (sender, receiver) |
| `notifications`  | auto-generated alerts                      | FK → users |

All child tables use `ON DELETE CASCADE`, and `CHECK` constraints enforce valid
emails, skill levels, statuses, ratings (1–5), and non-empty messages.

### 4.2 Views (5)

| View               | What it provides |
|--------------------|------------------|
| `v_user_profiles`  | profile + avg rating + completed sessions + teach/learn skill lists |
| `v_session_details`| session + skill name + both users' names + meeting link |
| `v_skill_matches`  | learner ↔ teacher pairs per skill |
| `v_mutual_matches` | pairs where both can teach each other something |
| `v_leaderboard`    | users ranked by rating, then completed sessions |

### 4.3 Functions (2)

- `fn_avg_rating(user_id)` — average rating received by a user.
- `fn_sessions_completed(user_id)` — count of completed sessions involving the user.

### 4.4 Triggers (7)

| Trigger            | When | What it does |
|--------------------|------|--------------|
| `trg_users_bi`     | before insert on users | lowercases/trims email |
| `trg_requests_bi`  | before insert on requests | blocks self-requests and duplicate pairs |
| `trg_sessions_bi`  | before insert on sessions | only accepted connections; auto-generates a Jitsi meeting link if none given |
| `trg_reviews_bi`   | before insert on reviews | only completed sessions; reviewer/reviewee must be the session's two users |
| `trg_requests_ai`  | after insert on requests | notifies the receiver |
| `trg_requests_au`  | after update on requests | notifies the requester on accept/reject |
| `trg_sessions_ai`  | after insert on sessions | notifies both users about the new session |

### 4.5 Stored Procedures (14, all `rpc_*`)

`rpc_add_skill` (transactional: creates skill if new + links it, rolls back on error),
`rpc_remove_skill`, `rpc_send_request`, `rpc_respond_request`, `rpc_cancel_request`,
`rpc_schedule_session`, `rpc_complete_session`, `rpc_cancel_session`,
`rpc_submit_review`, `rpc_add_milestone` (auto-creates a plan if none exists),
`rpc_toggle_milestone`, `rpc_remove_milestone`, `rpc_send_message`
(only accepted connections), `rpc_mark_notifications_read`.

Each procedure enforces ownership/status rules and raises a clear error
(`SIGNAL SQLSTATE '45000'`) that the app prints to the user.

## 5. Features → Code → DB Mapping

| Menu option | App method | DAO method | DB object used |
|---|---|---|---|
| 1. My Profile | `userDao.printProfile` | `UserDao` | `v_user_profiles` |
| 2. Update Profile | `updateProfile()` | `UserDao.update` | `users` (CHECK constraints) |
| 3. My Skills | `skillDao.printUserSkills` | `SkillDao` | `user_skills` JOIN `skills` |
| 4. Add Skill | `addSkill()` | `SkillDao.addSkill` | `rpc_add_skill` |
| 5. Remove Skill | `removeSkill()` | `SkillDao.removeSkill` | `rpc_remove_skill` |
| 6. Find Matches | `findMatches()` | `SkillDao` | `v_skill_matches`, `v_mutual_matches` |
| 7. Browse Users | `userDao.printAllUsers` | `UserDao` | `v_user_profiles` |
| 8. Send Request | `sendRequest()` | `RequestDao.send` | `rpc_send_request` + triggers |
| 9. My Requests | `myRequests()` | `RequestDao` | `requests JOIN users` (names), `rpc_respond_request`, `rpc_cancel_request` |
| 10. Schedule Session | `scheduleSession()` | `SessionDao.schedule` | `rpc_schedule_session` + triggers |
| 11. My Sessions | `mySessions()` | `SessionDao` | `v_session_details`, `rpc_complete_session`, `rpc_cancel_session` |
| 12. Submit Review | `submitReview()` | `ReviewDao.submit` | `rpc_submit_review` + `trg_reviews_bi` |
| 13. My Reviews | `reviewDao.printReceived` | `ReviewDao` | `reviews` JOIN `users` |
| 14. Learning Plan | `learningPlan()` | `LearningPlanDao` | `learning_plans`, `milestones`, `rpc_add/toggle/remove_milestone` |
| 15. Send Message | `sendMessage()` | `MessageDao.send` | `rpc_send_message` |
| 16. View Conversation | `conversation()` | `MessageDao.getConversation` | `messages` |
| 17. Notifications | `notifications()` | `NotificationDao` | `notifications`, `rpc_mark_notifications_read` |
| 18. Leaderboard | `userDao.printLeaderboard` | `UserDao` | `v_leaderboard` |
| 19. Show Any Table | `showTable()` | `GenericDao.showTable` | any table (ResultSetMetaData) |

Login is **email-only** (the schema has no password column). Register creates a new
user with default `Beginner` / `Flexible`. The start menu also offers
**3. Demo User (Aarav Sharma)** — one keystroke auto-logs in as `aarav@chitkara.edu.in`
and opens the menu directly (handy for live demos).

### Console output conventions

- People are shown **by name, not bare ids**: My Requests prints From/To names,
  My Sessions prints `Name (id N)` for both participants, and the connection picker
  (`App.printConnections()`, used by Schedule Session / Send Message / View Conversation)
  prints `request 1 = Aarav Sharma (user id 1)`. Send Request lists all users first.
  Ids are kept only where the user has to type one.
- `GenericDao.showTable()` prints any table as a horizontal, fully aligned table with
  **no truncation**: pass 1 measures each column's widest value, pass 2 prints header
  and rows with `printf("%-" + width + "s")`. NULLs print as `NULL`.

## 6. Java Concepts Used

- **JDBC**: `MysqlDataSource`, `Connection`, `PreparedStatement` (parameterized CRUD),
  `CallableStatement` (`{call rpc_...}`), `ResultSet`, `ResultSetMetaData`,
  `Statement.RETURN_GENERATED_KEYS` (get new `user_id` after insert).
- **try-with-resources** for the `Connection` in `main`.
- **DAO pattern**: one class per table, shared connection, no SQL outside DAOs.
- **POJOs**: private fields + constructor + getters/setters + `toString`.
- **Stream API** (4 simple usages in `App.java`):
  - `milestones.stream().filter(Milestone::isDone).count()` — plan progress
  - `list.stream().filter(n -> !n.isRead()).count()` — unread notifications
  - `list.forEach(n -> ...)` — print notifications
  - `skills.forEach(s -> ...)` — print skill list
- Everything else is plain `for` loops, `if-else`, and `switch` — kept deliberately simple.

## 7. Setup & Run

### Prerequisites
1. JDK installed (`javac -version` works).
2. MySQL Server 8.x running on `localhost:3306`.

### Load the database (one time)
```bash
mysql -u root -p < database/SkillSync_MySQL_Workbench.sql
```
> The script uses `CREATE DATABASE IF NOT EXISTS` but `CREATE TABLE` without
> `IF NOT EXISTS` — if an old `skillsync` database exists, drop it first:
> `DROP DATABASE skillsync;`

### Credentials
`App.java` → `main()` connects as `root` / `ansh`. Change these two lines if your
MySQL credentials differ:
```java
ds.setUser("root");
ds.setPassword("ansh");
```

### Run
Double-click `run.bat`, or in the terminal:
```bash
javac -cp "lib/*" -d bin src/com/model/*.java src/com/dao/*.java src/App.java
java -cp "bin;lib/*" App
```

### Demo accounts (seed data, email-only login)
| Email | Name |
|---|---|
| `aarav@chitkara.edu.in` | Aarav Sharma (teaches HTML/CSS, 5.0 rating) |
| `diya@chitkara.edu.in` | Diya Verma (learning HTML/SQL, has a plan) |
| `kabir@chitkara.edu.in` | Kabir Singh (teaches Python/SQL) |
| `meera@chitkara.edu.in` | Meera Kapoor (teaches Graphic Design) |

### Suggested demo flow
1. Login as `diya@chitkara.edu.in` → My Profile → Find Matches (Diya ↔ Aarav for HTML).
2. My Sessions → complete session 1 → Submit Review for Aarav (rating 5).
3. Send Message to user 1 → View Conversation.
4. Notifications (auto-created by triggers) → mark read.
5. Leaderboard (ranked by rating) → Show Any Table → `users`.
6. Logout → Register a new user → add a skill (`SQL`, `learn`) → Find Matches → send a request to Kabir (id 3).

## 8. Troubleshooting

| Error | Fix |
|---|---|
| `Could not connect to MySQL` | Start the MySQL service; check port 3306 |
| `Access denied for user 'root'` | Fix `ds.setUser/setPassword` in `App.java` |
| `Unknown database 'skillsync'` | Load `database/SkillSync_MySQL_Workbench.sql` |
| `Table 'skillsync.users' doesn't exist` | Same — run the SQL file |
| Procedure errors like `You are not connected...` | Expected — DB rules are rejecting an invalid action |