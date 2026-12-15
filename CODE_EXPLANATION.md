# SkillSync — Code Explanation (Har File, Har Method, Hinglish)


Yeh file **poore code ka detail walkthrough** hai: connectivity kaise hai, files aapas
mein kaise judti hain, har method kya karta hai aur wahan kyun hai, aur chhote se
chhota JDK function kya kaam karta hai.


- `EXPLANATION.md` = quick summary + viva Q&A (pehle woh padho)
- `CODE_EXPLANATION.md` = yeh file, poori detail (code khol ke saath padho)
- `README.md` = setup, structure, feature→code→DB mapping

---

## 1. Connectivity — program MySQL se kaise judta hai

Poora chain:

```
run.bat
  → javac (compile: src/*.java  →  bin/*.class)
  → java App (run)
      → App.main()
          → MysqlDataSource (JDBC driver, lib/ wali jar se)
          → Connection (MySQL server se live connection)
          → 9 DAO objects (sabko wahi EK connection milta hai)
              → PreparedStatement / CallableStatement
                  → MySQL SkillSync DB (tables/views/triggers/procedures)
              → ResultSet → Model objects (POJOs)
          → App menus/input/print
```

### 1.1 `run.bat` — line by line

| Line | Kya karta hai | Kyun |
|---|---|---|
| `@echo off` | commands khud print nahi hote, sirf output dikhta hai | saaf output |
| `cd /d "%~dp0"` | bat file jis folder mein hai, wahan cd (`/d` = drive bhi change) | `lib/`, `src/`, `bin/` relative paths sahi milen, chahe bat kahin se chalao |
| `if not exist bin mkdir bin` | `bin` folder banao agar nahi hai | compiled `.class` files ka output folder |
| `javac -cp "lib/*" -d bin src/com/model/*.java src/com/dao/*.java src/App.java` | compile | `-cp "lib/*"` = JDBC jar compile-time pe chahiye (`MysqlDataSource` import hota hai); `-d bin` = classes bin mein; order model → dao → App kyunki App inpe depend karta hai |
| `if %errorlevel% neq 0 (...)` | compile fail hua toh message + pause + exit | aage badh ke purani classes run na hon |
| `java -cp "bin;lib/*" App` | run | classpath = `bin` (hamari classes) + `lib/*` (driver jar runtime pe chahiye); `App` = main class (default package mein hai, isliye sirf `App` likhte hain) |
| `pause` | window band nahi hoti | output padh sako |

### 1.2 JDBC driver jar ka role

- `lib/mysql-connector-j-26.10.0.jar` = MySQL ka **JDBC driver**.
- `java.sql.Connection`, `PreparedStatement` waghera **interfaces** JDK mein hain;
  unka MySQL-wala **implementation** is jar mein hai.
- Isi liye jar compile (`javac -cp`) aur run (`java -cp`) dono jagah classpath mein hai.
- `com.mysql.cj.jdbc.MysqlDataSource` class isi jar se import hoti hai.

### 1.3 `App.main()` ki connection lines

```java
MysqlDataSource ds = new MysqlDataSource();
ds.setDatabaseName("SkillSync");
ds.setUser("root");
ds.setPassword("ansh");
ds.setUrl("jdbc:mysql://localhost:3306/SkillSync?useSSL=false&allowPublicKeyRetrieval=true");
try (Connection connection = ds.getConnection()) { ... }
```

- `MysqlDataSource` = connection factory (driver ki class). Setter se config dete hain.
- URL ke tukde: `jdbc:mysql://` = protocol, `localhost` = server isi machine pe,
  `3306` = MySQL port, `/SkillSync` = database name.
- `useSSL=false` = local connection pe SSL encryption nahi chahiye.
- `allowPublicKeyRetrieval=true` = MySQL 8 ke default `caching_sha2_password`
  auth mein client ko server ki public key mangne ki permission (warna connect fail hota hai).
- `ds.getConnection()` = asli TCP connection khulta hai. Server band / password galat
  hua toh `SQLException` — neeche catch mein saaf message milta hai.
- `try (Connection connection = ...)` = **try-with-resources**: block khatam hote hi
  (chahe exception aaye) `connection.close()` automatic — resource leak nahi.

### 1.4 Ek connection, nau DAO — kyun?

- Har DAO ka constructor `Connection` leta hai aur `private final Connection connection`
  mein store karta hai. `main()` mein **wahi ek object** sabko pass hota hai.
- Fayda: ek hi DB session share hota hai, connection kholna/band karna ek hi jagah
  (`main`) se hota hai, DAO khud connection nahi banate (test/replace karna aasaan).
- `final` = ek baar set hone ke baad badal nahi sakta — DAO ki connection pakki rehti hai.

### 1.5 Files aapas mein kaise judti hain (packages + imports)

- `App.java` = **default package** (koi `package` line nahi) — isi liye `java App` chalta hai.
- `src/com/model/*.java` = `package com.model;` — sirf data classes (POJOs).
- `src/com/dao/*.java` = `package com.dao;` — sirf SQL classes.
- Import chain:
  - `App` → `com.dao` ki 9 classes + `com.model` ke woh POJOs jo use hote hain
    (`User`, `Skill`, `ConnectionRequest`, `LearningPlan`, `Milestone`, `Message`, `Notification`)
    + jar se `MysqlDataSource` + JDK se `Connection`, `SQLException`, `List`, `Scanner`.
  - Har `DAO` → apne `com.model` POJOs + `java.sql.*`.
  - `Model` → kuch import nahi (pure plain Java).
- Rule: **App mein SQL nahi, DAO mein input/output nahi (sirf error print), Model mein logic nahi.**
  Yehi separation of concerns hai.

### 1.6 `java.sql` ke objects — ek line mein

| Object | Kaam |
|---|---|
| `Connection` | DB se live connection; statements isi se bante hain |
| `Statement` | simple SQL bina parameters ke |
| `PreparedStatement` | SQL with `?` parameters — values baad mein bind hoti hain (SQL injection safe) |
| `CallableStatement` | stored procedure call: `{call rpc_x(?, ?)}` |
| `ResultSet` | query ka result table; cursor `next()` se aage badhta hai |
| `ResultSetMetaData` | result ke columns ki info (count, names) |
| `SQLException` | DB error; `getMessage()` se reason milta hai |

---

## 2. `App.java` — har field aur har method

### Fields (sab `static` kyun?)

- `static Scanner sc = new Scanner(System.in);` — keyboard input ka ek hi scanner
  poore app mein. `System.in` = standard input stream.
- 9 `static` DAO fields (`userDao`, `skillDao`, ... `genericDao`) — `main()` mein bante
  hain, baaki saare methods use karte hain.
- `static User me;` — abhi logged-in user ka object. `null` = koi login nahi.
  Logout pe `me = null`.
- **Sab static kyun:** `main` static hai aur hum bina `App` ka object banaye methods
  call karte hain (`menu()`, `login()`...). Static = class-level, object ki zaroorat nahi.
  Simple console style — koi object management nahi.

### `main(String[] args)`
- JVM ka entry point. `args` use nahi hote (command-line arguments nahi chahiye).
- Kaam: DataSource config → connection → 9 DAO objects → banner print → start loop.
- Start loop `while(true)`: 1 Login / 2 Register / 3 Demo User / 0 Exit.
  - `0` → `return` = main khatam = try-with-resources connection close.
  - `1` → `login()`; `me != null` hua toh `menu()`.
  - `2` → `register()`.
  - `3` → `userDao.getByEmail("aarav@chitkara.edu.in")` — seed demo user ka email
    hardcoded hai; milta hai toh welcome + seedha `menu()` (demo mein time bachta hai);
    nahi milta toh "database loaded?" message.
- `catch (SQLException e)` — connection fail pe saaf message + `e.getMessage()`.

### `register()`
- 3 inputs: name, email, college (`sc.nextLine().trim()`).
- `new User(0, name, email, college, "", "Beginner", "Flexible")` —
  **id 0 kyun:** DB ka `AUTO_INCREMENT` asli id dega; `UserDao.add()` generated keys
  se usse object mein set karta hai. Defaults schema ke CHECK constraints ke mutabik.
- `userDao.add(user)` → naya object (id ke saath) ya `null`; success pe id print.

### `login()`
- Sirf email poochta hai — **schema mein password column hai hi nahi**.
- `me = userDao.getByEmail(email)`; mila toh welcome, nahi toh register-first message.

### `menu()`
- `while(true)` + `switch(choice)` — har option ka apna chhota method/DAO call.
- Header mein `me.getName()` — kaun login hai dikhta rahe.
- `case 0`: `me = null` + `return` — logout, start loop pe wapas.
- `default`: invalid choice — loop chalta rehta hai.
- Pattern har option mein same: **input lo → DAO call → result print**.

### `updateProfile()`
- Field ka naam string mein lo (`name/college/bio/skill_level/availability`), nayi value lo.
- if-else chain se `me` ke setter pe value set karo (object pehle update hota hai).
- Galat field → message + `return`.
- `userDao.update(me)` → DB UPDATE; CHECK constraint fail (galat skill_level/availability)
  toh `false` → message mein valid values bata dete hain.

### `addSkill()` / `removeSkill()`
- `addSkill`: skill name + type (teach/learn) → `skillDao.addSkill` → DB procedure
  `rpc_add_skill` (transaction wala — skill create + link, fail pe rollback).
- `removeSkill`: **pehle `printUserSkills`** taaki user ko `userSkillId` dikhe,
  phir wahi id pooch ke `rpc_remove_skill`.

### `findMatches()`
- Do print calls: `printMatches` (learner↔teacher per skill) + `printMutualMatches`
  (dono ek-doosre ko sikha sakte hain). Dono views pe chalte hain.

### `printConnections()` — helper
- `requestDao.getForUser(me)` ki list mein se sirf `accepted` requests.
- Agar **main requester hoon** toh doosra banda receiver hai, warna requester —
  isliye if-else se sahi naam/id chunte hain.
- Print: `request 1 = Aarav Sharma (user id 1)` — request id aur user id dono naam ke saath.
- **Kyun helper:** Schedule Session, Send Message, View Conversation — teeno ko yahi
  list chahiye; ek jagah likha, teen jagah reuse (duplicate code nahi).

### `sendRequest()`
- Pehle `userDao.printAllUsers()` — id↔naam map dikhe taaki galat id na type ho.
- `readInt` se receiver id → `requestDao.send` → `rpc_send_request` + triggers
  (self/duplicate request DB rokta hai, notification trigger banata hai).

### `myRequests()`
- List lo; `isEmpty()` → "No requests yet" + return.
- `printf` se header + rows: **From/To naam** (ids nahi) — names model ke JOIN fields se.
- Pending-for-me loop: `receiverId == me && status pending` → `id (from Name)`.
- `requestId == 0` → skip. Action 1/2/3 → `respond(true)` / `respond(false)` / `cancel`.
- `ok` true → "Done." (DB rule toota toh DAO error print kar chuka hota hai).

### `scheduleSession()`
- `printConnections()` + `skillDao.getAll()` ki list `forEach` se print.
- Inputs: request id, skill id, date (`yyyy-MM-dd`), time (`HH:mm`).
- `date + " " + time + ":00"` → MySQL DATETIME format `yyyy-MM-dd HH:mm:ss` banaya
  (seconds `:00` add kiye) — string concatenation, koi date library nahi.
- `sessionDao.schedule` → `rpc_schedule_session`; trigger accepted-connection check
  karta hai aur meeting link na ho toh Jitsi link auto banata hai.

### `mySessions()`
- `sessionDao.printForUser` (view se naam + `(id N)` format).
- Session id 0 → skip; action 1 Complete / 2 Cancel → RPC procedures.

### `submitReview()`
- Pehle sessions print — **naam ke bagal mein id dikhti hai**, isliye reviewee ki id
  aasaani se milti hai.
- Inputs: session id, reviewee id, rating (1–5), text → `rpc_submit_review`.
- Trigger `trg_reviews_bi` validate karta hai: completed session + reviewer/reviewee
  wahi do users hon jinka session tha.

### `learningPlan()`
- `planDao.getPlan(me)` — plan nahi toh message (add milestone pe auto banega).
- Plan hai toh milestones lo; **Stream API**:
  `milestones.stream().filter(Milestone::isDone).count()` = done milestones ka count.
- For loop se checkbox print: `[x]` done / `[ ]` pending + id + step no + text.
- Action 1 add (text lo) / 2 toggle (id lo) / 3 remove (id lo) — teeno RPC procedures.

### `sendMessage()` / `conversation()`
- `sendMessage`: connections list → receiver id → body (`sc.nextLine()` **bina trim** —
  message ke spaces preserve) → `rpc_send_message` (sirf accepted connections, DB rule).
- `conversation`: connections list → other id → `userDao.getById` (null = user not found)
  → `messageDao.getConversation` (dono direction ke messages).
  - Sender label: `m.getSenderId() != me` hua toh `other.getName()` warna `"Me"`.
  - Print: `[timestamp] Sender: body`.

### `notifications()`
- List lo; **Stream**: `filter(n -> !n.isRead()).count()` = unread count.
- **Stream**: `forEach` se print; ternary `(n.isRead() ? "[read] " : "[NEW]  ")`.
- `y/n` input `equalsIgnoreCase("y")` — Y/y dono chalein.
- `markAllRead` → `rpc_mark_notifications_read`.

### `showTable()`
- Table name input → `genericDao.showTable(name)` — koi bhi table print.

### `readInt(String prompt)` — chhota helper, bada kaam
- Prompt print → `sc.nextLine().trim()` → `Integer.parseInt`.
- Galat input (letters etc.) pe `NumberFormatException` catch → **`-1` return**.
- Kyun: app crash nahi hota; `-1` kisi valid id se match nahi karta, isliye aage ke
  DB calls safe error dete hain. `nextInt()` isliye nahi use kiya kyunki woh newline
  buffer mein chhod deta hai aur agla `nextLine()` khali padh leta hai.

---

## 3. DAO classes — common pattern + har method

### Common pattern (sab 9 DAOs mein same)

```java
private final Connection connection;
public XxxDao(Connection connection) { this.connection = connection; }
```

- Har method `try-catch(SQLException)` mein: error pe `"Error: " + e.getMessage()`
  print karke `null` / `false` / khali list return — **menu chalta rehta hai**.
- Do tarah ke methods:
  1. **Query** → `PreparedStatement`/`Statement` → `ResultSet` → model object/list/print.
  2. **Action** → `CallableStatement` se `{call rpc_*(?)}` → `boolean` success.

### `UserDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `mapRow(rs)` (private) | ResultSet ki current row → `User` object | `getByEmail`/`getById` dono reuse karte hain — mapping ek jagah |
| `getByEmail(email)` | `SELECT * FROM users WHERE email = ?` | login isi se hota hai; `if (rs.next())` = pehli row |
| `getById(userId)` | same, id se | conversation mein doosre user ka naam lane ke liye |
| `add(user)` | INSERT + `Statement.RETURN_GENERATED_KEYS` | `getGeneratedKeys()` se naya `user_id` padhke `user.setUserId()` — register mein id print hoti hai |
| `update(user)` | UPDATE 5 fields `WHERE user_id = ?` | `executeUpdate() == 1` = ek row badli = success; CHECK fail toh SQLException → false |
| `printProfile(userId)` | `v_user_profiles` se ek row | rating/skills view mein ready hain; rating null → "No ratings yet" |
| `printAllUsers()` | view ki saari rows | browse users; rating null → `-` |
| `printLeaderboard()` | `v_leaderboard ORDER BY rank_no` | rank view khud calculate karta hai (correlated subquery) |

### `SkillDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `getAll()` | `SELECT * FROM skills ORDER BY name` | `Statement` (koi parameter nahi, isliye PreparedStatement zaroori nahi); schedule mein skill list |
| `printUserSkills(userId)` | `user_skills JOIN skills` | meri skills naam + type ke saath; remove se pehle bhi yahi dikhta hai |
| `addSkill(userId, name, type)` | `rpc_add_skill` | transaction DB mein: skill nayi ho toh create + link, fail pe rollback |
| `removeSkill(userId, userSkillId)` | `rpc_remove_skill` | ownership check DB mein |
| `printMatches(userId)` | `v_skill_matches` + 2 JOINs (learner/teacher names) | view ids deta hai, naam JOIN se |
| `printMutualMatches(userId)` | `v_mutual_matches JOIN users` | mutual pairs ke doosre bande ka naam |

### `RequestDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `send(requester, receiver)` | `rpc_send_request` | triggers: self/duplicate block + receiver ko notification |
| `getForUser(userId)` | `requests` + **2 JOIN users** (requester_name, receiver_name) | `WHERE requester_id = ? OR receiver_id = ?` — dono taraf ki requests; naam isi JOIN se aate hain |
| `respond(userId, requestId, accept)` | `rpc_respond_request(?, ?, ?)` | `setBoolean(3, accept)` — sirf receiver accept/reject kar sakta hai (DB rule) |
| `cancel(userId, requestId)` | `rpc_cancel_request` | sirf apni pending request cancel |

### `SessionDao`
| Method | Kya karta | Kyun/detail |
|---|---|---|
| `schedule(userId, requestId, skillId, when)` | `rpc_schedule_session(?, ?, ?, ?)` | `when` = `yyyy-MM-dd HH:mm:ss` string; trigger link auto-banata hai |
| `printForUser(userId)` | `v_session_details` | requester/receiver ko `Name (id N)` format mein chhapta hai — review mein id chunne ke liye |
| `complete(userId, sessionId)` | `rpc_complete_session` | status completed; review isi ke baad allowed |
| `cancel(userId, sessionId)` | `rpc_cancel_session` | ownership + status rules DB mein |

### `ReviewDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `submit(reviewer, session, reviewee, rating, text)` | `rpc_submit_review(5 params)` | trigger validate: completed session + sahi do users |
| `printReceived(userId)` | `reviews JOIN users` (reviewer ka naam) `WHERE reviewee_id = ?` | mujhe mile reviews; rating 1–5 CHECK DB mein |

### `LearningPlanDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `getPlan(userId)` | `SELECT ... LIMIT 1` | ek user ka pehla plan; nahi toh null |
| `getMilestones(planId)` | `ORDER BY step_no` | steps order mein; `getBoolean("is_done")` → boolean field |
| `addMilestone(userId, text)` | `rpc_add_milestone` | plan nahi toh procedure khud "My learning plan" banata hai; step no = MAX+1 |
| `toggleMilestone(userId, id)` | `rpc_toggle_milestone` | done ↔ not-done |
| `removeMilestone(userId, id)` | `rpc_remove_milestone` | ownership check |

### `MessageDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `send(sender, receiver, body)` | `rpc_send_message` | sirf accepted connections message kar sakte hain (DB rule) |
| `getConversation(a, b)` | 4 parameters: `(a→b) OR (b→a)` | dono direction ke messages; `ORDER BY created_at, message_id` = time order, same time pe id order |

### `NotificationDao`
| Method | Kya karta | Kyun / detail |
|---|---|---|
| `getForUser(userId)` | `ORDER BY notification_id DESC` | naya notification pehle |
| `markAllRead(userId)` | `rpc_mark_notifications_read` | ek call mein saare read |

### `GenericDao` — detail mein

**`showTable(tableName)`** — koi bhi table, horizontal aligned, poora data:
1. `select * from <table>` chalao; `ResultSetMetaData` se column count + names lo.
2. **Pass 1 (naapo):** `int[] width` ko column names ki length se start karo;
   rows padhte jao, har value ki length se `Math.max(width[i], value.length())` —
   yani har column ki sabse lambi value yaad rakho. null → `"NULL"`.
3. **Pass 2 (chhapo):** query dobara chalao; header aur har row ko
   `printf("%-" + (width[i] + 2) + "s", value)` se chhapo — har column apni width + 2 space mein.
- **Kyun do pass:** pehle poori table dekhe bina pata nahi chalta column kitna chauda
  chahiye. Fix width (`%-20s`) mein lambi value cut/misalign hoti; tabs (`\t`) fixed
  8-char stops pe rukte hain isliye align nahi kar sakte.
- `+2` = columns ke beech 2 space ka gap.

**`performTransaction(List<String> sqlCommands)`** — Java-side transaction:
1. `connection.setAutoCommit(false)` — ab har statement khud commit nahi hoga.
2. Loop mein saare SQL `executeUpdate` se chalao.
3. Sab chale toh `connection.commit()` — sab ek saath pakka.
4. Koi fail hua toh catch mein `connection.rollback()` — aadha-adhura data nahi.
5. `finally` mein `setAutoCommit(true)` — chahe kuch bhi ho, normal mode wapas.
- (DB-side transaction ka example `rpc_add_skill` procedure mein hai — START TRANSACTION + EXIT HANDLER.)

---

## 4. Model classes (POJOs) — anatomy + har class

### Common anatomy (sab 10 mein same)
- `private` fields = **encapsulation** (bahar se direct change nahi).
- Khali (no-arg) constructor = flexibility (baad mein setters se bhar sako).
- Full constructor = DAO ek line mein `new Xxx(rs.getInt(...), ...)` bana sake.
- Getters/setters = private fields padhne/likhne ka controlled tareeka.
- `toString()` = debug/print mein object ka saaf text.
- Koi annotation/framework nahi — **Plain Old Java Object**.

### Class ↔ table ↔ use

| Class | Table | Khaas baat / kahan use |
|---|---|---|
| `User` | users | `me` object; login/register/update; 7 fields (password nahi) |
| `Skill` | skills | `getAll()` list; schedule mein skill print |
| `UserSkill` | user_skills | POJO ready hai; abhi DAO print seedha ResultSet se karta hai |
| `ConnectionRequest` | requests | **2 extra fields `requesterName`, `receiverName`** — table mein nahi, JOIN se aate hain; myRequests/printConnections mein naam isi se |
| `Session` | sessions | POJO ready; print `v_session_details` se seedha hota hai |
| `Review` | reviews | POJO ready; print JOIN query se seedha hota hai |
| `LearningPlan` | learning_plans | `getPlan()` return karta hai |
| `Milestone` | milestones | boolean `isDone`; getter ka naam `isDone()` (boolean convention) — isi liye `Milestone::isDone` method reference chalta hai; setter `setDone()` |
| `Message` | messages | conversation list |
| `Notification` | notifications | boolean `isRead` + `isRead()`/`setRead()`; notifications list |

- `UserSkill`, `Session`, `Review` abhi instantiate nahi hote — har table ka POJO
  complete set ke liye hai; print wale DAOs ResultSet se seedha chhapte hain (kam code).
- Dates sab `String` mein hain (`created_at` etc.) — console print ke liye kaafi,
  koi date parsing nahi (simplicity).

---

## 5. Chhote se chhota function — glossary (kya, kahan, kyun)

### Input / String
| Function | Kya karta | Kahan / kyun |
|---|---|---|
| `sc.nextLine()` | poori line padhta hai (newline tak) | har input; `nextInt()` ke buffer-issue se bachne ke liye |
| `.trim()` | aage-peeche ke spaces hataata hai | galat spaces se email/field mismatch na ho |
| `.equals(x)` | string barabari check | field/status compare (`==` strings pe galat hota hai) |
| `.equalsIgnoreCase(x)` | case ignore karke compare | `y/Y` dono chalein |
| `Integer.parseInt(s)` | string → int | `readInt` mein; galat pe exception → -1 |
| `+` (string concat) | strings jodta hai | messages, datetime string, printf width string |
| `cond ? a : b` (ternary) | chhota if-else expression | `[read]/[NEW]`, `[x]/[ ]` labels |

### Print / format
| Function | Kya karta |
|---|---|
| `System.out.print` | bina newline ke print (prompts ke liye) |
| `System.out.println` | newline ke saath |
| `System.out.printf(fmt, ...)` | formatted print |
| `%-5s` / `%-20s` | string, 5/20 char jagah, **left-align** (`-` flag) |
| `%-5d` | integer, 5 char jagah, left-align |
| `%s` | string as-is (last column, padding nahi) |
| `%n` | platform-safe newline |
| `"%-" + width + "s"` | dynamic width wali printf (showTable) |

### Collections / Stream
| Function | Kya karta | Kahan |
|---|---|---|
| `new ArrayList<>()` | khali resizable list | DAOs result list banate hain |
| `list.add(x)` | item jodna | ResultSet rows |
| `list.isEmpty()` / `.size()` | khali? / kitne? | myRequests, conversation, plan progress |
| `list.stream()` | list pe pipeline kholna | 4 jagah |
| `.filter(cond)` | condition se chhantna | done milestones / unread notifications |
| `.count()` | ginna (long return) | progress/unread count |
| `.forEach(fn)` | har item pe kaam | skills/notifications print |
| `n -> ...` (lambda) | chhota anonymous function | filter/forEach ke andar |
| `Milestone::isDone` (method reference) | "har item ka isDone() call karo" | filter mein |
| `Math.max(a, b)` | bada wala | showTable width naapna |

### JDBC
| Function | Kya karta | Kahan / kyun |
|---|---|---|
| `connection.prepareStatement(sql)` | `?` wali SQL taiyar | values baad mein bind — injection safe |
| `connection.prepareCall("{call ...}")` | procedure call taiyar | rpc_* actions |
| `connection.createStatement()` | bina parameter wali SQL | getAll, showTable |
| `ps.setInt(i, v)` / `setString` / `setBoolean` | i-th `?` pe value bind | type-safe binding |
| `ps.executeQuery()` | SELECT chalao → ResultSet | reads |
| `ps.executeUpdate()` | INSERT/UPDATE/DELETE → kitni rows badli | add/update |
| `cs.execute()` | procedure chalao | actions (result set nahi chahiye) |
| `rs.next()` | cursor agli row pe; row hai toh true | while/if mein |
| `rs.getInt("col")` / `getString` / `getBoolean` | column ki value typed padho | mapping |
| `ps.getGeneratedKeys()` | AUTO_INCREMENT id ka ResultSet | add() mein naya user_id |
| `Statement.RETURN_GENERATED_KEYS` | insert ko bolo ids wapas karo | add() flag |
| `rs.getMetaData()` | columns ki info | showTable |
| `md.getColumnCount()` / `getColumnName(i)` | kitne columns / i-th naam | showTable (1-based index!) |
| `connection.setAutoCommit(false)` | manual commit mode | performTransaction |
| `connection.commit()` / `rollback()` | sab pakka / sab wapas | transaction |
| `e.getMessage()` | error ka text | har catch mein user ko reason |

---

## 6. End-to-end example — "Request bhejna" file hops ke saath

1. `App.menu()` case 8 → `App.sendRequest()`
2. `UserDao.printAllUsers()` → `v_user_profiles` SELECT → table print (id↔naam)
3. `App.readInt()` → receiver id
4. `RequestDao.send()` → `prepareCall("{call rpc_send_request(?, ?)}")` → `execute()`
5. MySQL: procedure INSERT → trigger `trg_requests_bi` (self/duplicate check) →
   trigger `trg_requests_ai` (receiver ko notification row)
6. DAO `true` return → App "Request sent."
7. Receiver ke `notifications()` mein woh trigger-wali notification dikhti hai —
   **Java ne notification nahi banaya, DB ne banaya.**

Yahi pattern har feature mein: App (input/print) → DAO (SQL/call) → DB (rules) → wapas.

---

## 7. Viva one-liners (layer-wise)

- **Connectivity:** "JDBC driver jar classpath mein hai; MysqlDataSource se ek Connection
  banta hai jo try-with-resources mein close hota hai; wahi connection nau DAOs share karte hain."
- **Files:** "App default package mein presentation hai, com.dao mein saara SQL,
  com.model mein POJOs; App DAOs ko call karta hai, DAOs models banate hain."
- **App:** "Har menu option ek chhota static method hai — input, DAO call, print.
  readInt galat input pe -1 deta hai isliye crash nahi hota."
- **DAO:** "Query methods PreparedStatement se ResultSet padhte hain; action methods
  CallableStatement se rpc_* procedures chalate hain; har catch error print karke
  false/null deta hai."
- **GenericDao:** "showTable do pass mein column widths naap ke %-Ns se aligned print
  karta hai; performTransaction commit/rollback karta hai."
- **Models:** "Har table ka POJO — private fields, constructors, getters/setters,
  toString; ConnectionRequest mein JOIN se aaye naam fields bhi hain."