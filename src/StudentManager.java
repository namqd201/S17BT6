import java.sql.*;

public class StudentManager {

    // 1. Thêm sinh viên mới (Có kiểm tra trùng Email)
    public void addStudent(Student student) {
        if (isEmailExists(student.getEmail())) {
            System.out.println("Lỗi: Email '" + student.getEmail() + "' đã tồn tại!");
            return;
        }

        String sql = "INSERT INTO Student (name, email) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.executeUpdate();
            System.out.println("Thêm sinh viên thành công!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. Thêm khóa học mới (Có kiểm tra trùng tên khóa học)
    public void addCourse(Course course) {
        if (isCourseTitleExists(course.getTitle())) {
            System.out.println("Lỗi: Khóa học '" + course.getTitle() + "' đã tồn tại!");
            return;
        }

        String sql = "INSERT INTO Course (title, credits) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, course.getTitle());
            pstmt.setInt(2, course.getCredits());
            pstmt.executeUpdate();
            System.out.println("Thêm khóa học thành công!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3. Ghi danh sinh viên vào khóa học
    public void enrollStudent(int studentId, int courseId) {
        if (!isStudentExists(studentId)) {
            System.out.println("Lỗi: Sinh viên ID " + studentId + " không tồn tại.");
            return;
        }
        if (!isCourseExists(courseId)) {
            System.out.println("Lỗi: Khóa học ID " + courseId + " không tồn tại.");
            return;
        }
        // Kiểm tra xem đã ghi danh chưa để tránh lỗi primary key
        if (isEnrolled(studentId, courseId)) {
            System.out.println("Lỗi: Sinh viên đã đăng ký khóa học này rồi.");
            return;
        }

        String sql = "INSERT INTO Enrollment (student_id, course_id, grade) VALUES (?, ?, NULL)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            pstmt.executeUpdate();
            System.out.println("Ghi danh thành công!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 4. Hiển thị sinh viên và điểm số (JOIN bảng)
    public void listStudentsAndGrades() {
        String sql = "SELECT s.id, s.name, c.title, e.grade " +
                "FROM Enrollment e " +
                "JOIN Student s ON e.student_id = s.id " +
                "JOIN Course c ON e.course_id = c.id " +
                "ORDER BY s.id";

        System.out.println("\n--- DANH SÁCH SINH VIÊN & ĐIỂM ---");
        System.out.printf("%-5s %-20s %-20s %-10s\n", "ID", "Tên SV", "Khóa học", "Điểm");
        System.out.println("----------------------------------------------------------");

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String title = rs.getString("title");
                double grade = rs.getDouble("grade");

                // Xử lý hiển thị nếu điểm là null (rs.getDouble trả về 0.0 nếu null, cần check wasNull)
                String gradeStr = rs.wasNull() ? "Chưa có" : String.valueOf(grade);

                System.out.printf("%-5d %-20s %-20s %-10s\n", id, name, title, gradeStr);
            }
            if (!hasData) {
                System.out.println("Chưa có dữ liệu ghi danh nào.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 5. Cập nhật điểm cho sinh viên
    public void updateStudentGrade(int studentId, int courseId, double grade) {
        if (!isEnrolled(studentId, courseId)) {
            System.out.println("Lỗi: Sinh viên chưa đăng ký khóa học này nên không thể nhập điểm.");
            return;
        }

        String sql = "UPDATE Enrollment SET grade = ? WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, grade);
            pstmt.setInt(2, studentId);
            pstmt.setInt(3, courseId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Cập nhật điểm thành công!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Các hàm phụ trợ (Helpers) ---

    private boolean isEmailExists(String email) {
        return checkExists("SELECT count(*) FROM Student WHERE email = ?", email);
    }

    private boolean isCourseTitleExists(String title) {
        return checkExists("SELECT count(*) FROM Course WHERE title = ?", title);
    }

    private boolean isStudentExists(int id) {
        return checkExistsInt("SELECT count(*) FROM Student WHERE id = ?", id);
    }

    private boolean isCourseExists(int id) {
        return checkExistsInt("SELECT count(*) FROM Course WHERE id = ?", id);
    }

    private boolean isEnrolled(int studentId, int courseId) {
        String sql = "SELECT count(*) FROM Enrollment WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper cho String param
    private boolean checkExists(String sql, String param) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, param);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper cho Int param
    private boolean checkExistsInt(String sql, int param) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, param);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}