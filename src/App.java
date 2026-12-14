import com.dao.GenericDao;
import com.dao.LearningPlanDao;
import com.dao.MessageDao;
import com.dao.NotificationDao;
import com.dao.RequestDao;
import com.dao.ReviewDao;
import com.dao.SessionDao;
import com.dao.SkillDao;
import com.dao.UserDao;
import com.model.ConnectionRequest;
import com.model.LearningPlan;
import com.model.Message;
import com.model.Milestone;
import com.model.Notification;
import com.model.Skill;
import com.model.User;
import com.mysql.cj.jdbc.MysqlDataSource;
import com.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class App {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        MysqlDataSource ds = new MysqlDataSource();
        ds.setDatabaseName("SkillSync");
        ds.setUser("skillsync");
        ds.setPassword("skillsync123");
        ds.setUrl("jdbc:mysql://localhost:3306/SkillSync?useSSL=false&allowPublicKeyRetrieval=true");

        try (Connection connection = ds.getConnection()) {
            UserDao userDao = new UserDao(connection);
            SkillDao skillDao = new SkillDao(connection);
            RequestDao requestDao = new RequestDao(connection);
            SessionDao sessionDao = new SessionDao(connection);
            ReviewDao reviewDao = new ReviewDao(connection);
            LearningPlanDao planDao = new LearningPlanDao(connection);
            MessageDao messageDao = new MessageDao(connection);
            NotificationDao notificationDao = new NotificationDao(connection);
            GenericDao genericDao = new GenericDao(connection);

            System.out.println("==============================================");
            System.out.println("   SkillSync - Skill Exchange (Console App)   ");
            System.out.println("==============================================");

            while (true) {
                System.out.println("\n1. Login");
                System.out.println("2. Register");
                System.out.println("0. Exit");
                int choice = readInt("Enter your choice: ");

                if (choice == 0) {
                    System.out.println("Bye!");
                    return;
                } else if (choice == 2) {
                    register(userDao);
                } else if (choice == 1) {
                    User me = login(userDao);
                    if (me != null) {
                        mainMenu(me, userDao, skillDao, requestDao, sessionDao,
                                reviewDao, planDao, messageDao, notificationDao, genericDao);
                    }
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL. Is the server running and SkillSync loaded?");
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void register(UserDao userDao) {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine();
        System.out.print("College: ");
        String college = sc.nextLine().trim();

        User user = new User(0, name, email, PasswordUtil.hash(password), college, "", "Beginner", "Flexible");
        User added = userDao.add(user);
        if (added != null) {
            System.out.println("Registered successfully! Your user id is " + added.getUserId() + ". Please login.");
        } else {
            System.out.println("Registration failed.");
        }
    }

    static User login(UserDao userDao) {
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = userDao.getByEmail(email);
        if (user != null && PasswordUtil.verify(password, user.getPasswordHash())) {
            System.out.println("Welcome, " + user.getName() + "!");
            return user;
        }
        System.out.println("Invalid email or password.");
        return null;
    }

    static void mainMenu(User me, UserDao userDao, SkillDao skillDao, RequestDao requestDao,
                         SessionDao sessionDao, ReviewDao reviewDao, LearningPlanDao planDao,
                         MessageDao messageDao, NotificationDao notificationDao, GenericDao genericDao) {
        int myId = me.getUserId();
        while (true) {
            System.out.println("\n---------- SkillSync Menu (" + me.getName() + ") ----------");
            System.out.println("1. My Profile            2. Update Profile");
            System.out.println("3. My Skills             4. Add Skill");
            System.out.println("5. Remove Skill          6. Find Matches");
            System.out.println("7. Browse Users          8. Send Connection Request");
            System.out.println("9. My Requests           10. Schedule Session");
            System.out.println("11. My Sessions          12. Submit Review");
            System.out.println("13. My Reviews           14. Learning Plan");
            System.out.println("15. Send Message         16. View Conversation");
            System.out.println("17. Notifications        18. Leaderboard");
            System.out.println("19. Show Any Table       0. Logout");
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    userDao.printProfile(myId);
                    break;

                case 2:
                    updateProfile(me, userDao);
                    break;

                case 3:
                    skillDao.printUserSkills(myId);
                    break;

                case 4: {
                    System.out.print("Skill name: ");
                    String skillName = sc.nextLine().trim();
                    System.out.print("Type (teach / learn): ");
                    String type = sc.nextLine().trim();
                    if (skillDao.addSkill(myId, skillName, type)) {
                        System.out.println("Skill added.");
                    }
                    break;
                }

                case 5: {
                    skillDao.printUserSkills(myId);
                    int userSkillId = readInt("Enter userSkillId to remove: ");
                    if (skillDao.removeSkill(myId, userSkillId)) {
                        System.out.println("Skill removed.");
                    }
                    break;
                }

                case 6:
                    skillDao.printMatches(myId);
                    skillDao.printMutualMatches(myId);
                    break;

                case 7:
                    userDao.printAllUsers();
                    break;

                case 8: {
                    int receiverId = readInt("Enter user id to connect with: ");
                    if (requestDao.send(myId, receiverId)) {
                        System.out.println("Request sent.");
                    }
                    break;
                }

                case 9: {
                    List<ConnectionRequest> requests = requestDao.getForUser(myId);
                    if (requests.isEmpty()) {
                        System.out.println("No requests yet.");
                        break;
                    }
                    System.out.printf("%-5s %-20s %-20s %-10s %s%n", "ID", "From", "To", "Status", "Date");
                    for (ConnectionRequest r : requests) {
                        User from = userDao.getById(r.getRequesterId());
                        User to = userDao.getById(r.getReceiverId());
                        System.out.printf("%-5d %-20s %-20s %-10s %s%n",
                                r.getRequestId(), from.getName(), to.getName(), r.getStatus(), r.getCreatedAt());
                    }
                    List<ConnectionRequest> pendingForMe = requests.stream()
                            .filter(r -> r.getReceiverId() == myId && r.getStatus().equals("pending"))
                            .collect(Collectors.toList());
                    System.out.println("Pending requests for you: "
                            + pendingForMe.stream().map(r -> String.valueOf(r.getRequestId())).collect(Collectors.joining(", ")));
                    int requestId = readInt("Enter request id to accept/reject/cancel (0 to skip): ");
                    if (requestId != 0) {
                        int action = readInt("1. Accept  2. Reject  3. Cancel : ");
                        boolean ok = false;
                        if (action == 1) ok = requestDao.respond(myId, requestId, true);
                        else if (action == 2) ok = requestDao.respond(myId, requestId, false);
                        else if (action == 3) ok = requestDao.cancel(myId, requestId);
                        if (ok) System.out.println("Done.");
                    }
                    break;
                }

                case 10: {
                    List<ConnectionRequest> accepted = requestDao.getForUser(myId).stream()
                            .filter(r -> r.getStatus().equals("accepted"))
                            .collect(Collectors.toList());
                    if (accepted.isEmpty()) {
                        System.out.println("You have no accepted connections yet.");
                        break;
                    }
                    System.out.println("Accepted connections (request ids): "
                            + accepted.stream().map(r -> String.valueOf(r.getRequestId())).collect(Collectors.joining(", ")));
                    List<Skill> skills = skillDao.getAll();
                    System.out.println("Skills: " + skills.stream()
                            .map(s -> s.getSkillId() + "=" + s.getName()).collect(Collectors.joining(", ")));
                    int requestId = readInt("Request id: ");
                    int skillId = readInt("Skill id: ");
                    System.out.print("Date and time (yyyy-MM-dd HH:mm): ");
                    String when = sc.nextLine().trim();
                    try {
                        LocalDateTime.parse(when, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                        if (sessionDao.schedule(myId, requestId, skillId, when + ":00")) {
                            System.out.println("Session scheduled.");
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid date format. Use yyyy-MM-dd HH:mm, e.g. 2026-12-20 18:30");
                    }
                    break;
                }

                case 11: {
                    sessionDao.printForUser(myId);
                    int sessionId = readInt("Enter session id to complete/cancel (0 to skip): ");
                    if (sessionId != 0) {
                        int action = readInt("1. Complete  2. Cancel : ");
                        boolean ok = false;
                        if (action == 1) ok = sessionDao.complete(myId, sessionId);
                        else if (action == 2) ok = sessionDao.cancel(myId, sessionId);
                        if (ok) System.out.println("Done.");
                    }
                    break;
                }

                case 12: {
                    sessionDao.printForUser(myId);
                    int sessionId = readInt("Completed session id: ");
                    int revieweeId = readInt("Reviewee user id (the other person): ");
                    int rating = readInt("Rating (1-5): ");
                    System.out.print("Review text: ");
                    String text = sc.nextLine().trim();
                    if (reviewDao.submit(myId, sessionId, revieweeId, rating, text)) {
                        System.out.println("Review submitted.");
                    }
                    break;
                }

                case 13:
                    reviewDao.printReceived(myId);
                    break;

                case 14: {
                    LearningPlan plan = planDao.getPlan(myId);
                    if (plan == null) {
                        System.out.println("No learning plan yet. Add a milestone to create one.");
                    } else {
                        List<Milestone> milestones = planDao.getMilestones(plan.getPlanId());
                        long done = milestones.stream().filter(Milestone::isDone).count();
                        System.out.println("\nPlan: " + plan.getTitle() + "  (" + done + "/" + milestones.size() + " done)");
                        milestones.forEach(m -> System.out.println(
                                (m.isDone() ? "[x] " : "[ ] ") + m.getMilestoneId() + ". (step " + m.getStepNo() + ") " + m.getMilestoneText()));
                    }
                    int action = readInt("1. Add milestone  2. Toggle done  3. Remove milestone  0. Back : ");
                    if (action == 1) {
                        System.out.print("Milestone text: ");
                        if (planDao.addMilestone(myId, sc.nextLine().trim())) System.out.println("Milestone added.");
                    } else if (action == 2) {
                        if (planDao.toggleMilestone(myId, readInt("Milestone id: "))) System.out.println("Toggled.");
                    } else if (action == 3) {
                        if (planDao.removeMilestone(myId, readInt("Milestone id: "))) System.out.println("Removed.");
                    }
                    break;
                }

                case 15: {
                    int receiverId = readInt("Send message to user id: ");
                    System.out.print("Message: ");
                    String body = sc.nextLine();
                    if (messageDao.send(myId, receiverId, body)) {
                        System.out.println("Message sent.");
                    }
                    break;
                }

                case 16: {
                    int otherId = readInt("Conversation with user id: ");
                    User other = userDao.getById(otherId);
                    if (other == null) {
                        System.out.println("User not found.");
                        break;
                    }
                    List<Message> messages = messageDao.getConversation(myId, otherId);
                    if (messages.isEmpty()) System.out.println("No messages yet.");
                    messages.forEach(m -> System.out.println("[" + m.getCreatedAt() + "] "
                            + (m.getSenderId() == myId ? "Me" : other.getName()) + ": " + m.getBody()));
                    break;
                }

                case 17: {
                    List<Notification> notifications = notificationDao.getForUser(myId);
                    long unread = notifications.stream().filter(n -> !n.isRead()).count();
                    System.out.println("You have " + unread + " unread notification(s).");
                    notifications.forEach(n -> System.out.println(
                            (n.isRead() ? "[read] " : "[NEW]  ") + n.getCreatedAt() + " - " + n.getMessage()));
                    System.out.print("Mark all as read? (y/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                        notificationDao.markAllRead(myId);
                        System.out.println("All marked read.");
                    }
                    break;
                }

                case 18:
                    userDao.printLeaderboard();
                    break;

                case 19:
                    System.out.print("Enter table name: ");
                    genericDao.showTable(sc.nextLine().trim());
                    break;

                case 0:
                    System.out.println("Logged out.");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    static void updateProfile(User me, UserDao userDao) {
        System.out.println("Fields: name, college, bio, skill_level, availability");
        System.out.print("Which field to update: ");
        String field = sc.nextLine().trim();
        System.out.print("New value: ");
        String value = sc.nextLine().trim();
        switch (field) {
            case "name": me.setName(value); break;
            case "college": me.setCollege(value); break;
            case "bio": me.setBio(value); break;
            case "skill_level": me.setSkillLevel(value); break;
            case "availability": me.setAvailability(value); break;
            default:
                System.out.println("Invalid field!");
                return;
        }
        if (userDao.update(me)) {
            System.out.println("Profile updated.");
        } else {
            System.out.println("Update failed (skill_level must be Beginner/Intermediate/Advanced, availability must be Flexible/Weekday evenings/Weekends).");
        }
    }

    static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}