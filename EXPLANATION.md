# SkillSync — Samjhne / Samjhane ki Guide (Hinglish)

Yeh file padhke poora project kisi ko bhi easily explain kar sakte ho.
Pehle 30-second summary, phir layer-by-layer detail, phir viva questions.
**Har method ka detail chahiye toh `CODE_EXPLANATION.md` padho** — connectivity,
file-connections, har function ka kaam aur "kyun hai", chhote JDK functions ki glossary.

---

## 1. 30-Second Summary (sabse pehle yeh bolo)

> "SkillSync ek console-based Java + MySQL application hai jisme students ek-doosre
> ko skills teach/learn karte hain. User apni skills add karta hai, system matches
> dhoondhta hai (jo seekhna chahta hai usse jo sikha sakta hai), connection request
> bhejta hai, session schedule karta hai, baad mein review deta hai. Leaderboard
> ratings se banta hai. Poora business logic MySQL ke triggers aur stored procedures
> mein hai, Java sirf input/output aur JDBC calls karta hai. Koi framework nahi,
> koi React nahi — sab terminal pe chalta hai."

---

## 2. Architecture — 3 Layer (diagram bana ke samjhao)

```
User (terminal)
   ↓ Scanner se input
App.java            → menus, prompts, print (koi SQL nahi)
   ↓ method call
DAO classes         → saara SQL yahan (PreparedStatement / CallableStatement)
   ↓ JDBC
MySQL SkillSync DB  → tables + views + triggers + procedures
```

**Ek line mein:** "App input leta hai, DAO database se baat karta hai, Model
classes rows ko Java objects mein rakhti hain."

### Ek action ka poora flow (example: Request bhejna)

1. User menu mein `8` choose karta hai → `App.sendRequest()` chalta hai.
2. App receiver ki id poochta hai → `requestDao.send(myId, receiverId)` call karta hai.
3. `RequestDao.send()` → `CallableStatement` se `{call rpc_send_request(?, ?)}` chalata hai.
4. MySQL procedure `requests` table mein row insert karta hai.
5. **Trigger `trg_requests_bi`** pehle check karta hai: self-request? duplicate pair?
   Galat hua toh error signal karta hai.
6. Insert ke baad **trigger `trg_requests_ai`** receiver ke liye notification bana deta hai.
7. App ko `true` milta hai → "Request sent." print hota hai.

**Yeh flow kisi bhi feature ke liye same pattern follow karta hai.** Agar koi puche
"koi bhi ek feature samjhao" — yeh example de do.

---

## 3. File-by-File Explanation

### `App.java` (main class — sirf input/output)

- `main()`: `MysqlDataSource` se connection banata hai (root/ansh), saare DAO objects
  banata hai (sabko **ek hi connection** milta hai), phir login/register ka loop chalata hai.
  Loop mein option **3. Demo User** bhi hai — `aarav@chitkara.edu.in` se auto-login
  karke seedha menu khol deta hai (demo mein time bachta hai).
- `login()`: sirf email poochta hai (DB mein password column hai hi nahi) →
  `userDao.getByEmail()` → user mila toh `me` variable mein store.
- `register()`: name/email/college leta hai → `userDao.add()` → naya user ban jata hai
  (default level Beginner, availability Flexible).
- `menu()`: `while(true)` + `switch` — **har option ka apna chhota method** hai.
- Har method ka pattern same: **input lo → DAO call karo → result print karo**.
- `printConnections()`: chhota helper jo accepted connections ko
  `request 1 = Aarav Sharma (user id 1)` format mein dikhata hai — Schedule Session,
  Send Message aur View Conversation teeno isko call karte hain, taaki id ke saath
  naam bhi dikhe. Send Request pehle `printAllUsers()` se poori user list dikhata hai.
- Lists mein **naam dikhte hain, nangi id nahi**: My Requests mein From/To naam,
  My Sessions mein `Name (id N)`. Id sirf wahan hai jahan user ko type karni hai.
- `readInt()`: helper — number parse karta hai, galat input pe -1 deta hai (crash nahi hota).
- Connection **try-with-resources** mein hai — program band hote hi automatically close.

### `com/model/` — 10 POJO classes (har table ka ek)

Example `User.java` = `users` table ka ek row:
- private fields (`userId`, `name`, `email`, ...)
- constructor, getters/setters, `toString()`

`ConnectionRequest.java` mein do extra fields hain — `requesterName`, `receiverName` —
jo table mein nahi, balki `users` ke JOIN se aate hain (naam dikhane ke liye).

**Kyun?** ResultSet se row padhke object banate hain, phir list mein rakhke
aasaani se print/pass kar sakte hain. Isse code organized rehta hai.

### `com/dao/` — 9 DAO classes (saara SQL yahan)

Har DAO ka constructor `Connection` leta hai. Do tarah ke methods:

1. **Simple queries** → `PreparedStatement`:
   - `UserDao.getByEmail()` → `SELECT * FROM users WHERE email = ?`
   - `UserDao.add()` → INSERT + `RETURN_GENERATED_KEYS` se naya `user_id` milta hai
   - `MessageDao.getConversation()` → dono direction ke messages SELECT
   - `RequestDao.getForUser()` → `requests` ko `users` se **do baar JOIN** karta hai
     (requester ka naam, receiver ka naam) taaki list mein id ki jagah naam dikhe
2. **Procedure calls** → `CallableStatement`:
   - `RequestDao.send()` → `{call rpc_send_request(?, ?)}`
   - `SessionDao.schedule()` → `{call rpc_schedule_session(?, ?, ?, ?)}`
   - DB rule todta hai toh SQLException aata hai, DAO uska message print karke
     `false` return karta hai — app crash nahi hota.

**Print methods** (`printProfile`, `printLeaderboard`, `printMatches`...):
views pe SELECT karke `printf` se table format mein print karte hain.

**`GenericDao`** (mock project se same idea):
- `showTable(tableName)` → koi bhi table horizontal, aligned, poore data ke saath print.
  Do pass: pehle query se har column ki sabse lambi value naapo (`Math.max`),
  phir doosri query se header/rows ko `printf("%-" + width + "s")` se chhapo.
  NULL `NULL` dikhta hai. Naapna isliye zaroori hai ki fix width mein lambi value
  ya cut hoti ya agle column ko dhakka deti.
- `performTransaction(list)` → multiple SQL ek transaction mein (commit/rollback).

---

## 4. Database — Kya Kyun Hai (yeh part sabse important hai)

### Tables (10) — relations yaad rakho

```
users ──< user_skills >── skills        (kaun kya teach/learn karta hai)
users ──< requests >── users            (requester, receiver)
requests ──< sessions >── skills        (session kis connection ka, kis skill ka)
sessions ──< reviews >── users          (reviewer, reviewee)
users ──< learning_plans ──< milestones (plan ke steps)
users ──< messages / notifications
```

- **Foreign Keys + ON DELETE CASCADE**: user delete hua toh uske skills, requests,
  messages sab automatically delete — orphan rows nahi bante.
- **CHECK constraints**: rating 1–5 hi ho, status valid ho, email mein `@` ho,
  skill_level Beginner/Intermediate/Advanced hi ho. DB khud galat data rokta hai.
- **UNIQUE constraints**: ek pair ke beech ek hi request, ek session pe ek user ka
  ek hi review, ek skill ek type se ek baar.

### Views (5) — "ready-made JOIN queries"

View = saved SELECT query jo table jaisi dikhti hai. Data store nahi hota,
har baar fresh compute hota hai.

| View | Kyun banaya |
|---|---|
| `v_user_profiles` | profile + rating + skills ek hi jagah (3-4 JOINs bach gaye) |
| `v_session_details` | session ke saath skill aur dono users ke naam |
| `v_skill_matches` | learner-teacher matching (self-join on user_skills) |
| `v_mutual_matches` | dono ek-doosre ko kuch sikha sakte hain |
| `v_leaderboard` | rank = 1 + kitne users mujhse better hain (subquery) |

**Viva line:** "View se complex JOIN logic ek baar likha, Java ko bas
`SELECT * FROM view` karna padta hai."

### Functions (2) — chhota reusable calculation

- `fn_avg_rating(user_id)` → us user ka average rating (reviews se AVG).
- `fn_sessions_completed(user_id)` → uske completed sessions ka COUNT.
- Dono `v_user_profiles` view ke andar use hote hain.

**Function vs Procedure:** function value return karta hai aur SELECT mein call
ho sakta hai; procedure action karta hai (INSERT/UPDATE), `CALL` se chalta hai.

### Triggers (7) — automatic hone wale kaam

**BEFORE INSERT (validation/defaults):**
- `trg_users_bi` → email ko lowercase/trim karta hai.
- `trg_requests_bi` → self-request aur duplicate pair rokta hai (SIGNAL se error).
- `trg_sessions_bi` → sirf accepted connection pe session; meeting link na ho toh
  **automatic Jitsi link generate** karta hai (UUID se).
- `trg_reviews_bi` → sirf completed session ka review; reviewer/reviewee wahi do
  users hone chahiye jinka session tha.

**AFTER (notifications):**
- `trg_requests_ai` → request aayi toh receiver ko notification.
- `trg_requests_au` → accept/reject hua toh requester ko notification.
- `trg_sessions_ai` → naya session bana toh dono users ko notification.

**Viva line:** "Notifications Java se nahi bhejte — DB trigger khud bana deta hai,
isliye koi bhi client (app/Workbench) se data change ho, notification pakka banta hai."

### Stored Procedures (14, `rpc_*`) — business logic DB mein

Har procedure ek user action hai: add skill, send request, schedule session, etc.

**Kyun procedures mein logic rakha?**
1. Rules ek jagah hain — Java thin rehta hai.
2. Ownership check hota hai: `rpc_respond_request` sirf receiver hi accept kar sakta hai,
   `rpc_cancel_request` sirf apni pending request cancel kar sakta hai.
3. Galat action pe `SIGNAL SQLSTATE '45000'` se saaf error message milta hai
   jo app user ko dikha deta hai.

**Special — `rpc_add_skill` (transaction wala):**
- Skill exist karti hai toh use karo, warna nayi banao + user se link karo.
- `START TRANSACTION` + `EXIT HANDLER` → koi bhi step fail hua toh `ROLLBACK`,
  aadha-adhura data nahi bachta. **Yeh transaction ka example hai — viva mein zaroor bolo.**

**Special — `rpc_add_milestone`:** plan nahi hai toh pehle "My learning plan"
auto-create karta hai, phir `MAX(step_no)+1` se agla step number deta hai.

---

## 5. Stream API — 4 Jagah (bas itna hi use hua hai)

| Kahan | Code | Ek line mein samjhao |
|---|---|---|
| Learning plan progress | `milestones.stream().filter(Milestone::isDone).count()` | "List ko stream banaya, sirf done wale filter kiye, gin liye" |
| Unread notifications | `list.stream().filter(n -> !n.isRead()).count()` | "Jo read nahi hain unko filter karke count" |
| Notifications print | `list.forEach(n -> System.out.println(...))` | "Har notification pe ek print chalaya" |
| Skills print | `skills.forEach(s -> System.out.println(...))` | "Har skill ko id = name format mein print" |

**3 concepts:** `stream()` = list pe pipeline, `filter()` = condition se chhantna,
`count()`/`forEach()` = result lena / har item pe kaam.
`Milestone::isDone` = method reference ("har item ka isDone() call karo").
`n -> ...` = lambda (chhota anonymous function).

Baaki poora code plain for-loops aur if-else hai — simplicity ke liye.

---

## 6. Viva Questions & Ready Answers

**Q: PreparedStatement kyun use kiya, Statement kyun nahi?**
A: Parameters `?` se bind hote hain, values SQL ka hissa nahi banti — **SQL injection
se safe**. Statement mein string concatenation karni padti jo unsafe hai.

**Q: CallableStatement kya hai?**
A: Stored procedure call karne ke liye — `connection.prepareCall("{call rpc_send_request(?, ?)}")`.

**Q: DAO pattern kya hai?**
A: Data Access Object — har table ka ek class jo saara SQL rakhta hai. App ko SQL
nahi pata, DAO ko input/output nahi pata. Separation of concerns.

**Q: POJO kya hai?**
A: Plain Old Java Object — private fields, constructor, getters/setters. Koi
framework annotation nahi. Yahan har table ka model POJO hai.

**Q: View aur table mein difference?**
A: Table data store karta hai; view sirf ek saved SELECT hai, data har baar
base tables se fresh aata hai.

**Q: Trigger aur procedure mein difference?**
A: Trigger INSERT/UPDATE/DELETE pe **automatically** chalta hai; procedure ko
**explicitly CALL** karna padta hai.

**Q: Transaction kahan use hua?**
A: `rpc_add_skill` procedure mein — skill create + link ek logical operation hai,
`START TRANSACTION` aur exit handler mein `ROLLBACK`. Java side pe
`GenericDao.performTransaction()` bhi commit/rollback karta hai.

**Q: ON DELETE CASCADE kya karta hai?**
A: Parent row delete hone pe child rows automatically delete — referential
integrity bina orphan rows ke.

**Q: CHECK constraint ka example?**
A: `rating BETWEEN 1 AND 5`, `status IN ('pending','accepted','rejected')`,
email mein `@` hona. Galat data DB level pe reject hota hai.

**Q: Naya user_id kaise milta hai insert ke baad?**
A: `AUTO_INCREMENT` column + JDBC mein `Statement.RETURN_GENERATED_KEYS`,
phir `getGeneratedKeys()` se ResultSet se id padhte hain.

**Q: try-with-resources kyun?**
A: `Connection` automatically close ho jata hai chahe exception aaye — resource leak nahi.

**Q: Index kyun banaye?**
A: Frequently searched columns pe (college, skill_type, scheduled_at, messages pair,
notifications user+read) — SELECT fast hota hai.

**Q: Matching kaise kaam karti hai?**
A: `v_skill_matches` view `user_skills` ka self-join hai — ek user ka 'learn' row
doosre user ke 'teach' row se same skill_id pe match karta hai. Mutual match =
dono direction mein match.

**Q: Leaderboard rank kaise banta hai?**
A: `v_leaderboard` mein rank = 1 + (kitne users ki rating mujhse zyada hai, ya
rating barabar hai par sessions zyada hain) — correlated subquery.

**Q: Login mein password kyun nahi?**
A: Real schema mein password column hai hi nahi — email-only login hai. Schema
ke hisaab se code banaya hai.

**Q: Error aaye toh app crash kyun nahi hota?**
A: Har DAO method try-catch mein hai — SQLException ka message print karke
null/false return karta hai, menu chalta rehta hai.

**Q: Lists mein id ki jagah naam kaise aate hain?**
A: `RequestDao.getForUser()` `requests` ko `users` se do baar JOIN karta hai
(requester + receiver ke naam). Sessions wala view (`v_session_details`) pehle se
naam deta hai, usme `Name (id N)` format add kiya. `App.printConnections()` accepted
connections ko `request 1 = Aarav Sharma (user id 1)` dikhata hai. Id sirf wahan
rehti hai jahan user ko input mein type karni hai.

**Q: Show Any Table ke columns align kaise hote hain, bina data cut kiye?**
A: Do pass — pehli query mein har column ki sabse lambi value ki width naapte hain
(`Math.max`), doosri query mein header aur rows ko `printf("%-" + width + "s")` se
print karte hain. Fix width (`%-20s`) mein lambi value cut hoti ya misalign hoti;
tabs (`\t`) fixed 8-char stops pe rukte hain isliye align nahi kar sakte.

---

## 7. Practical Demo Script (order mein dikhao)

1. `run.bat` chalao → menu aayega.
2. Login: `diya@chitkara.edu.in` (seed user, email-only).
   (Jaldi demo karna ho toh start menu mein **3. Demo User** dabao — Aarav se auto-login.)
3. **1. My Profile** → view se rating/skills dikhte hain.
4. **6. Find Matches** → Diya↔Aarav (HTML), Diya↔Kabir (SQL).
5. **11. My Sessions** → session 1 complete karo.
6. **12. Submit Review** → session 1, reviewee 1 (Aarav), rating 5.
   (Sessions table mein `Aarav Sharma (id 1)` dikhta hai, isliye reviewee id aasaani se milti hai.
   Trigger validate karta hai: completed session + sahi do users.)
7. **15. Send Message** → user 1 ko message; **16. View Conversation** mein dikhega.
8. **17. Notifications** → triggers ke banaye alerts dikhao, mark read.
9. **18. Leaderboard** → Aarav top pe (5.0 rating).
10. **19. Show Any Table** → `users` ya `reviews` dikhao (GenericDao).
11. Logout → **Register** naya user → **4. Add Skill** (SQL, learn) →
    **8. Send Request** Kabir (id 3) ko → batao notification trigger se bana.
12. MySQL Workbench kholke `SELECT * FROM notifications;` dikhao — proof ki
    notification DB trigger ne banaya, Java ne nahi.

**Galat action bhi dikhao (negative test):** khud ko request bhejo (id apna hi) →
trigger error dega: "A user cannot send a request to themselves". Yeh dikhane se
DB-level validation ka proof milta hai.

---

## 8. Common Errors (agar demo mein aa jaye)

| Error | Matlab / Fix |
|---|---|
| `Could not connect to MySQL` | MySQL service band hai — start karo |
| `Access denied for user 'root'` | App.java mein password galat — apna MySQL password dalo |
| `Unknown database 'skillsync'` | SQL file load nahi hui — `mysql -u root -p < database/SkillSync_MySQL_Workbench.sql` |
| `You are not connected with this person yet` | Expected error — session sirf accepted connection pe banta hai |
| `Only completed sessions can be reviewed` | Expected — pehle session complete karo |
| `A request between these two users already exists` | Expected — duplicate request trigger rokta hai |