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

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner sc = new Scanner(System.in);

    // sab DAO objects ek hi connection use karte hain, main() mein bante hain
    static UserDao userDao;
    static SkillDao skillDao;
    static RequestDao requestDao;
    static SessionDao sessionDao;
    static ReviewDao reviewDao;
    static LearningPlanDao planDao;
    static MessageDao messageDao;
    static NotificationDao notificationDao;
    static GenericDao genericDao;

    static User me; // abhi logged-in user

    public static void main(String[] args) {
        MysqlDataSource ds = new MysqlDataSource();
        ds.setDatabaseName("SkillSync");
        ds.setUser("root");
        ds.setPassword("ansh");
        ds.setUrl("jdbc:mysql://localhost:3306/SkillSync?useSSL=false&allowPublicKeyRetrieval=true");

        try (Connection connection = ds.getConnection()) {
            userDao = new UserDao(connection);
            skillDao = new SkillDao(connection);
            requestDao = new RequestDao(connection);
            sessionDao = new SessionDao(connection);
            reviewDao = new ReviewDao(connection);
            planDao = new LearningPlanDao(connection);
            messageDao = new MessageDao(connection);
            notificationDao = new NotificationDao(connection);
            genericDao = new GenericDao(connection);

            System.out.println("==============================================");
            System.out.println("   SkillSync - Skill Exchange (Console App)   ");
            System.out.println("==============================================");

            while (true) {
                System.out.println("\n1. Login");
                System.out.println("2. Register");
                System.out.println("3. Demo User (Aarav Sharma)");
                System.out.println("0. Exit");
                int choice = readInt("Enter your choice: ");

                if (choice == 0) {
                    System.out.println("Bye!");
                    return;
                } else if (choice == 1) {
                    login();
                    if (me != null) {
                        menu();
                    }
                } else if (choice == 2) {
                    register();
                } else if (choice == 3) {
                    me = userDao.getByEmail("aarav@chitkara.edu.in");
                    if (me != null) {
                        System.out.println("Welcome, " + me.getName() + "! (demo login)");
                        menu();
                    } else {
                        System.out.println("Demo user not found. Is the SkillSync database loaded?");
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

    static void register() {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("College: ");
        String college = sc.nextLine().trim();

        User user = new User(0, name, email, college, "", "Beginner", "Flexible");
        User added = userDao.add(user);
        if (added != null) {
            System.out.println("Registered successfully! Your user id is " + added.getUserId() + ". Please login.");
        } else {
            System.out.println("Registration failed.");
        }
    }

    static void login() {
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        me = userDao.getByEmail(email);
        if (me != null) {
            System.out.println("Welcome, " + me.getName() + "!");
        } else {
            System.out.println("No account found with this email. Please register first.");
        }
    }

    static void menu() {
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
                case 1: userDao.printProfile(me.getUserId()); break;
                case 2: updateProfile(); break;
                case 3: skillDao.printUserSkills(me.getUserId()); break;
                case 4: addSkill(); break;
                case 5: removeSkill(); break;
                case 6: findMatches(); break;
                case 7: userDao.printAllUsers(); break;
                case 8: sendRequest(); break;
                case 9: myRequests(); break;
                case 10: scheduleSession(); break;
                case 11: mySessions(); break;
                case 12: submitReview(); break;
                case 13: reviewDao.printReceived(me.getUserId()); break;
                case 14: learningPlan(); break;
                case 15: sendMessage(); break;
                case 16: conversation(); break;
                case 17: notifications(); break;
                case 18: userDao.printLeaderboard(); break;
                case 19: showTable(); break;
                case 0:
                    System.out.println("Logged out.");
                    me = null;
                    return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void updateProfile() {
        System.out.println("Fields: name, college, bio, skill_level, availability");
        System.out.print("Which field to update: ");
        String field = sc.nextLine().trim();
        System.out.print("New value: ");
        String value = sc.nextLine().trim();

        if (field.equals("name")) {
            me.setName(value);
        } else if (field.equals("college")) {
            me.setCollege(value);
        } else if (field.equals("bio")) {
            me.setBio(value);
        } else if (field.equals("skill_level")) {
            me.setSkillLevel(value);
        } else if (field.equals("availability")) {
            me.setAvailability(value);
        } else {
            System.out.println("Invalid field!");
            return;
        }

        if (userDao.update(me)) {
            System.out.println("Profile updated.");
        } else {
            System.out.println("Update failed. skill_level must be Beginner/Intermediate/Advanced and availability must be Flexible/Weekday evenings/Weekends.");
        }
    }

    static void addSkill() {
        System.out.print("Skill name: ");
        String skillName = sc.nextLine().trim();
        System.out.print("Type (teach / learn): ");
        String type = sc.nextLine().trim();
        if (skillDao.addSkill(me.getUserId(), skillName, type)) {
            System.out.println("Skill added.");
        }
    }

    static void removeSkill() {
        skillDao.printUserSkills(me.getUserId());
        int userSkillId = readInt("Enter userSkillId to remove: ");
        if (skillDao.removeSkill(me.getUserId(), userSkillId)) {
            System.out.println("Skill removed.");
        }
    }

    static void findMatches() {
        skillDao.printMatches(me.getUserId());
        skillDao.printMutualMatches(me.getUserId());
    }

    // accepted connections ko naam + ids ke saath dikhata hai
    static void printConnections() {
        List<ConnectionRequest> requests = requestDao.getForUser(me.getUserId());
        System.out.println("Your accepted connections:");
        for (ConnectionRequest r : requests) {
            if (r.getStatus().equals("accepted")) {
                if (r.getRequesterId() == me.getUserId()) {
                    System.out.println("  request " + r.getRequestId() + " = "
                            + r.getReceiverName() + " (user id " + r.getReceiverId() + ")");
                } else {
                    System.out.println("  request " + r.getRequestId() + " = "
                            + r.getRequesterName() + " (user id " + r.getRequesterId() + ")");
                }
            }
        }
    }

    static void sendRequest() {
        userDao.printAllUsers();
        int receiverId = readInt("Enter user id to connect with: ");
        if (requestDao.send(me.getUserId(), receiverId)) {
            System.out.println("Request sent.");
        }
    }

    static void myRequests() {
        List<ConnectionRequest> requests = requestDao.getForUser(me.getUserId());
        if (requests.isEmpty()) {
            System.out.println("No requests yet.");
            return;
        }

        System.out.printf("%-5s %-20s %-20s %-10s %s%n", "ID", "From", "To", "Status", "Date");
        for (ConnectionRequest r : requests) {
            System.out.printf("%-5d %-20s %-20s %-10s %s%n",
                    r.getRequestId(), r.getRequesterName(), r.getReceiverName(), r.getStatus(), r.getCreatedAt());
        }

        System.out.print("Pending requests for you: ");
        for (ConnectionRequest r : requests) {
            if (r.getReceiverId() == me.getUserId() && r.getStatus().equals("pending")) {
                System.out.print(r.getRequestId() + " (from " + r.getRequesterName() + ") ");
            }
        }
        System.out.println();

        int requestId = readInt("Enter request id to accept/reject/cancel (0 to skip): ");
        if (requestId == 0) {
            return;
        }
        int action = readInt("1. Accept  2. Reject  3. Cancel : ");
        boolean ok = false;
        if (action == 1) {
            ok = requestDao.respond(me.getUserId(), requestId, true);
        } else if (action == 2) {
            ok = requestDao.respond(me.getUserId(), requestId, false);
        } else if (action == 3) {
            ok = requestDao.cancel(me.getUserId(), requestId);
        }
        if (ok) {
            System.out.println("Done.");
        }
    }

    static void scheduleSession() {
        printConnections();

        List<Skill> skills = skillDao.getAll();
        System.out.println("Skills:");
        // Stream API: har skill pe print
        skills.forEach(s -> System.out.println("  " + s.getSkillId() + " = " + s.getName()));

        int requestId = readInt("Request id: ");
        int skillId = readInt("Skill id: ");
        System.out.print("Date (yyyy-MM-dd): ");
        String date = sc.nextLine().trim();
        System.out.print("Time (HH:mm): ");
        String time = sc.nextLine().trim();

        if (sessionDao.schedule(me.getUserId(), requestId, skillId, date + " " + time + ":00")) {
            System.out.println("Session scheduled.");
        }
    }

    static void mySessions() {
        sessionDao.printForUser(me.getUserId());
        int sessionId = readInt("Enter session id to complete/cancel (0 to skip): ");
        if (sessionId == 0) {
            return;
        }
        int action = readInt("1. Complete  2. Cancel : ");
        boolean ok = false;
        if (action == 1) {
            ok = sessionDao.complete(me.getUserId(), sessionId);
        } else if (action == 2) {
            ok = sessionDao.cancel(me.getUserId(), sessionId);
        }
        if (ok) {
            System.out.println("Done.");
        }
    }

    static void submitReview() {
        sessionDao.printForUser(me.getUserId());
        int sessionId = readInt("Completed session id: ");
        int revieweeId = readInt("Reviewee user id (the other person): ");
        int rating = readInt("Rating (1-5): ");
        System.out.print("Review text: ");
        String text = sc.nextLine().trim();
        if (reviewDao.submit(me.getUserId(), sessionId, revieweeId, rating, text)) {
            System.out.println("Review submitted.");
        }
    }

    static void learningPlan() {
        LearningPlan plan = planDao.getPlan(me.getUserId());
        if (plan == null) {
            System.out.println("No learning plan yet. Add a milestone to create one.");
        } else {
            List<Milestone> milestones = planDao.getMilestones(plan.getPlanId());
            // Stream API: done milestones filter karke count
            long done = milestones.stream().filter(Milestone::isDone).count();
            System.out.println("\nPlan: " + plan.getTitle() + "  (" + done + "/" + milestones.size() + " done)");
            for (Milestone m : milestones) {
                String box = "[ ] ";
                if (m.isDone()) {
                    box = "[x] ";
                }
                System.out.println(box + m.getMilestoneId() + ". (step " + m.getStepNo() + ") " + m.getMilestoneText());
            }
        }

        int action = readInt("1. Add milestone  2. Toggle done  3. Remove milestone  0. Back : ");
        if (action == 1) {
            System.out.print("Milestone text: ");
            String text = sc.nextLine().trim();
            if (planDao.addMilestone(me.getUserId(), text)) {
                System.out.println("Milestone added.");
            }
        } else if (action == 2) {
            int milestoneId = readInt("Milestone id: ");
            if (planDao.toggleMilestone(me.getUserId(), milestoneId)) {
                System.out.println("Toggled.");
            }
        } else if (action == 3) {
            int milestoneId = readInt("Milestone id: ");
            if (planDao.removeMilestone(me.getUserId(), milestoneId)) {
                System.out.println("Removed.");
            }
        }
    }

    static void sendMessage() {
        printConnections();
        int receiverId = readInt("Send message to user id: ");
        System.out.print("Message: ");
        String body = sc.nextLine();
        if (messageDao.send(me.getUserId(), receiverId, body)) {
            System.out.println("Message sent.");
        }
    }

    static void conversation() {
        printConnections();
        int otherId = readInt("Conversation with user id: ");
        User other = userDao.getById(otherId);
        if (other == null) {
            System.out.println("User not found.");
            return;
        }
        List<Message> messages = messageDao.getConversation(me.getUserId(), otherId);
        if (messages.isEmpty()) {
            System.out.println("No messages yet.");
        }
        for (Message m : messages) {
            String sender = "Me";
            if (m.getSenderId() != me.getUserId()) {
                sender = other.getName();
            }
            System.out.println("[" + m.getCreatedAt() + "] " + sender + ": " + m.getBody());
        }
    }

    static void notifications() {
        List<Notification> list = notificationDao.getForUser(me.getUserId());
        // Stream API: unread notifications filter karke count
        long unread = list.stream().filter(n -> !n.isRead()).count();
        System.out.println("You have " + unread + " unread notification(s).");
        // Stream API: har notification pe print
        list.forEach(n -> System.out.println((n.isRead() ? "[read] " : "[NEW]  ")
                + n.getCreatedAt() + " - " + n.getMessage()));
        System.out.print("Mark all as read? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            notificationDao.markAllRead(me.getUserId());
            System.out.println("All marked read.");
        }
    }

    static void showTable() {
        System.out.print("Enter table name: ");
        genericDao.showTable(sc.nextLine().trim());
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