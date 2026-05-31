import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SeedApiTestData {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        String port = args.length > 1 ? args[1] : "3306";
        String user = args.length > 2 ? args[2] : "root";
        String password = args.length > 3 ? args[3] : "123456";
        String database = args.length > 4 ? args[4] : "webkhoahocon";

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false);
            try {
                ensureReviewsTable(connection);
                int adminRoleId = ensureRole(connection, "Admin");
                int studentRoleId = ensureRole(connection, "Student");
                int teacherRoleId = ensureRole(connection, "Teacher");

                int adminUserId = ensureUser(
                        connection,
                        "admin",
                        "admin@khoahocon.com",
                        "Admin123!",
                        "Hoạt động"
                );
                int studentUserId = ensureUser(
                        connection,
                        "nguyenvan",
                        "nguyenvan@gmail.com",
                        "Student123!",
                        "Hoạt động"
                );
                int student2UserId = ensureUser(
                        connection,
                        "phamthuy",
                        "phamthuy@gmail.com",
                        "Student123!",
                        "Hoạt động"
                );
                int teacherUserId = ensureUser(
                        connection,
                        "tranthuy",
                        "tranthuy@gmail.com",
                        "Teacher123!",
                        "Hoạt động"
                );

                ensureUserRole(connection, adminUserId, adminRoleId);
                ensureUserRole(connection, studentUserId, studentRoleId);
                ensureUserRole(connection, student2UserId, studentRoleId);
                ensureUserRole(connection, teacherUserId, teacherRoleId);

                int catProgramming = ensureCategory(connection, "Lập trình", null);
                int catDesign = ensureCategory(connection, "Thiết kế", null);
                int catEnglish = ensureCategory(connection, "Anh văn", null);
                int catCooking = ensureCategory(connection, "Nấu ăn", null);

                int javaCourseId = ensureCourse(
                        connection,
                        "Lập trình Java căn bản",
                        "Khóa học Java cho người mới bắt đầu: cú pháp, OOP và ứng dụng thực tế.",
                        catProgramming,
                        "149000.00",
                        "src/assets/img/java-course.png"
                );
                int uiuxCourseId = ensureCourse(
                        connection,
                        "Thiết kế UI/UX cơ bản",
                        "Thiết kế giao diện với Figma, wireframe, prototype và nguyên lý UX.",
                        catDesign,
                        "189000.00",
                        "src/assets/img/uiux-course.png"
                );
                int englishCourseId = ensureCourse(
                        connection,
                        "Tiếng Anh giao tiếp hàng ngày",
                        "Luyện giao tiếp tiếng Anh thực tế cho công việc và du lịch.",
                        catEnglish,
                        "129000.00",
                        "src/assets/img/english-course.png"
                );

                ensureLesson(connection, javaCourseId, 1, "Giới thiệu Java và môi trường phát triển", "java-intro.mp4", 900);
                ensureLesson(connection, javaCourseId, 2, "Biến, kiểu dữ liệu và cấu trúc điều khiển", "java-basics.mp4", 1100);
                ensureLesson(connection, javaCourseId, 3, "OOP trong Java: lớp, đối tượng, kế thừa", "java-oop.mp4", 1200);

                ensureLesson(connection, uiuxCourseId, 1, "Nguyên lý thiết kế UI/UX", "uiux-intro.mp4", 840);
                ensureLesson(connection, uiuxCourseId, 2, "Wireframe và prototype", "uiux-wireframe.mp4", 980);
                ensureLesson(connection, uiuxCourseId, 3, "Thực hành Figma cơ bản", "uiux-figma.mp4", 1020);

                ensureLesson(connection, englishCourseId, 1, "Chào hỏi và tự giới thiệu", "english-intro.mp4", 760);
                ensureLesson(connection, englishCourseId, 2, "Hỏi đường & mua sắm", "english-everyday.mp4", 930);
                ensureLesson(connection, englishCourseId, 3, "Giao tiếp nơi công sở", "english-meeting.mp4", 1040);

                connection.commit();

                System.out.println("Seed completed.");
                System.out.println("adminEmail=admin@khoahocon.com");
                System.out.println("adminPassword=Admin123!");
                System.out.println("student1Email=nguyenvan@gmail.com");
                System.out.println("student2Email=phamthuy@gmail.com");
                System.out.println("teacherEmail=tranthuy@gmail.com");
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private static int ensureRole(Connection connection, String roleName) throws Exception {
        Integer existingId = queryForInt(connection, "SELECT RoleID FROM roles WHERE RoleName = ?", roleName);
        if (existingId != null) {
            return existingId;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO roles (RoleName) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setString(1, roleName);
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private static int ensureUser(Connection connection,
                                  String username,
                                  String email,
                                  String rawPassword,
                                  String status) throws Exception {
        Integer existingId = queryForInt(connection, "SELECT UserID FROM users WHERE email = ?", email);
        String hashedPassword = ENCODER.encode(rawPassword);

        if (existingId != null) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE users SET UserName = ?, password = ?, status = ?, CreateTime = ? WHERE UserID = ?"
            )) {
                statement.setString(1, username);
                statement.setString(2, hashedPassword);
                statement.setString(3, status);
                statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                statement.setInt(5, existingId);
                statement.executeUpdate();
            }
            return existingId;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO users (UserName, password, email, status, CreateTime) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setString(1, username);
            statement.setString(2, hashedPassword);
            statement.setString(3, email);
            statement.setString(4, status);
            statement.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private static void ensureUserRole(Connection connection, int userId, int roleId) throws Exception {
        Integer existingId = queryForInt(
                connection,
                "SELECT UserRoleID FROM user_role WHERE UserID = ? AND RoleID = ?",
                userId,
                roleId
        );
        if (existingId != null) {
            return;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO user_role (UserID, RoleID) VALUES (?, ?)"
        )) {
            statement.setInt(1, userId);
            statement.setInt(2, roleId);
            statement.executeUpdate();
        }
    }

    private static int ensureCategory(Connection connection, String categoryName, Integer parentId) throws Exception {
        Integer existingId = queryForInt(connection, "SELECT CategoryID FROM categories WHERE CategoryName = ?", categoryName);
        if (existingId != null) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE categories SET ParentID = ? WHERE CategoryID = ?"
            )) {
                if (parentId == null) {
                    statement.setNull(1, java.sql.Types.INTEGER);
                } else {
                    statement.setInt(1, parentId);
                }
                statement.setInt(2, existingId);
                statement.executeUpdate();
            }
            return existingId;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO categories (CategoryName, ParentID) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setString(1, categoryName);
            if (parentId == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, parentId);
            }
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private static int ensureCourse(Connection connection,
                                    String courseName,
                                    String description,
                                    int categoryId,
                                    String price,
                                    String image) throws Exception {
        Integer existingId = queryForInt(connection, "SELECT CourseID FROM courses WHERE CourseName = ?", courseName);
        if (existingId != null) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE courses SET description = ?, CategoryID = ?, price = ?, imag = ?, CreatedAt = ? WHERE CourseID = ?"
            )) {
                statement.setString(1, description);
                statement.setInt(2, categoryId);
                statement.setBigDecimal(3, new java.math.BigDecimal(price));
                statement.setString(4, image);
                statement.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                statement.setInt(6, existingId);
                statement.executeUpdate();
            }
            return existingId;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO courses (CourseName, description, CategoryID, price, CreatedAt, imag) VALUES (?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setString(1, courseName);
            statement.setString(2, description);
            statement.setInt(3, categoryId);
            statement.setBigDecimal(4, new java.math.BigDecimal(price));
            statement.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            statement.setString(6, image);
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private static int ensureLesson(Connection connection,
                                    int courseId,
                                    int orderIndex,
                                    String lessonTitle,
                                    String videoUrl,
                                    int duration) throws Exception {
        Integer existingId = queryForInt(
                connection,
                "SELECT LessonID FROM lessons WHERE CourseID = ? AND OrderIndex = ?",
                courseId,
                orderIndex
        );
        if (existingId != null) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lessons SET LessonTitle = ?, videourl = ?, Duration = ?, CreatedAt = ? WHERE LessonID = ?"
            )) {
                statement.setString(1, lessonTitle);
                statement.setString(2, videoUrl);
                statement.setInt(3, duration);
                statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                statement.setInt(5, existingId);
                statement.executeUpdate();
            }
            return existingId;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO lessons (CourseID, LessonTitle, videourl, Duration, OrderIndex, CreatedAt) VALUES (?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setInt(1, courseId);
            statement.setString(2, lessonTitle);
            statement.setString(3, videoUrl);
            statement.setInt(4, duration);
            statement.setInt(5, orderIndex);
            statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private static void cleanupUserFlowData(Connection connection,
                                            int studentUserId,
                                            int freeCourseId,
                                            int paidCourseId) throws Exception {
        deleteReviews(connection, studentUserId, paidCourseId);
        deleteWishlist(connection, studentUserId, paidCourseId);

        List<Integer> enrollmentIds = listIds(
                connection,
                "SELECT EnrollmentID FROM enrollment WHERE UserID = ? AND CourseID IN (?, ?)",
                studentUserId,
                freeCourseId,
                paidCourseId
        );
        for (Integer enrollmentId : enrollmentIds) {
            execute(connection, "DELETE FROM lesson_progress WHERE EnrollmentID = ?", enrollmentId);
        }
        execute(
                connection,
                "DELETE FROM enrollment WHERE UserID = ? AND CourseID IN (?, ?)",
                studentUserId,
                freeCourseId,
                paidCourseId
        );

        List<Integer> orderIds = listIds(
                connection,
                "SELECT OrderID FROM orders WHERE UserID = ? AND notes LIKE ?",
                studentUserId,
                "%API_TEST%"
        );
        for (Integer orderId : orderIds) {
            execute(connection, "DELETE FROM order_details WHERE OrderID = ?", orderId);
            execute(connection, "DELETE FROM orders WHERE OrderID = ?", orderId);
        }
    }

    private static void ensureReviewsTable(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS reviews (" +
                            "ReviewID INT NOT NULL AUTO_INCREMENT," +
                            "UserID INT," +
                            "CourseID INT," +
                            "Rating INT NOT NULL," +
                            "Comment TEXT," +
                            "CreatedAt DATETIME," +
                            "PRIMARY KEY (ReviewID)," +
                            "CONSTRAINT FK_reviews_user FOREIGN KEY (UserID) REFERENCES users (UserID)," +
                            "CONSTRAINT FK_reviews_course FOREIGN KEY (CourseID) REFERENCES courses (CourseID)" +
                            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );
        }
    }

    private static void deleteReviews(Connection connection, int userId, int courseId) throws Exception {
        execute(connection, "DELETE FROM reviews WHERE UserID = ? AND CourseID = ?", userId, courseId);
    }

    private static void deleteWishlist(Connection connection, int userId, int courseId) throws Exception {
        execute(connection, "DELETE FROM wishlist WHERE UserID = ? AND CourseID = ?", userId, courseId);
    }

    private static void execute(Connection connection, String sql, Object... params) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            statement.executeUpdate();
        }
    }

    private static Integer queryForInt(Connection connection, String sql, Object... params) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
                return null;
            }
        }
    }

    private static List<Integer> listIds(Connection connection, String sql, Object... params) throws Exception {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ids.add(resultSet.getInt(1));
                }
            }
        }
        return ids;
    }

    private static void bind(PreparedStatement statement, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    private static int generatedId(PreparedStatement statement) throws Exception {
        try (ResultSet resultSet = statement.getGeneratedKeys()) {
            if (!resultSet.next()) {
                throw new IllegalStateException("Cannot read generated id.");
            }
            return resultSet.getInt(1);
        }
    }
}
