import java.util.Scanner;

public class Main {
    private static StudentManager manager = new StudentManager();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n========= HỆ THỐNG QUẢN LÝ SINH VIÊN =========");
            System.out.println("1. Thêm sinh viên mới");
            System.out.println("2. Thêm khóa học mới");
            System.out.println("3. Ghi danh sinh viên vào khóa học");
            System.out.println("4. Cập nhật điểm cho sinh viên");
            System.out.println("5. Hiển thị danh sách sinh viên & điểm");
            System.out.println("0. Thoát");
            System.out.print("Mời bạn chọn: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ!");
                continue;
            }

            switch (choice) {
                case 1:
                    inputStudent();
                    break;
                case 2:
                    inputCourse();
                    break;
                case 3:
                    inputEnrollment();
                    break;
                case 4:
                    inputUpdateGrade();
                    break;
                case 5:
                    manager.listStudentsAndGrades();
                    break;
                case 0:
                    System.out.println("Đã thoát chương trình.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void inputStudent() {
        try {
            System.out.print("Nhập tên sinh viên: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) throw new Exception("Tên không được để trống");

            System.out.print("Nhập email: ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) throw new Exception("Email không được để trống");

            manager.addStudent(new Student(name, email));
        } catch (Exception e) {
            System.out.println("Lỗi nhập liệu: " + e.getMessage());
        }
    }

    private static void inputCourse() {
        try {
            System.out.print("Nhập tên khóa học: ");
            String title = scanner.nextLine().trim();
            if (title.isEmpty()) throw new Exception("Tên khóa học không được để trống");

            System.out.print("Nhập số tín chỉ: ");
            int credits = Integer.parseInt(scanner.nextLine());
            if (credits <= 0) throw new Exception("Tín chỉ phải lớn hơn 0");

            manager.addCourse(new Course(title, credits));
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: Tín chỉ phải là số nguyên.");
        } catch (Exception e) {
            System.out.println("Lỗi nhập liệu: " + e.getMessage());
        }
    }

    private static void inputEnrollment() {
        try {
            System.out.print("Nhập ID Sinh viên: ");
            int sId = Integer.parseInt(scanner.nextLine());
            System.out.print("Nhập ID Khóa học: ");
            int cId = Integer.parseInt(scanner.nextLine());

            manager.enrollStudent(sId, cId);
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: ID phải là số nguyên.");
        }
    }

    private static void inputUpdateGrade() {
        try {
            System.out.print("Nhập ID Sinh viên: ");
            int sId = Integer.parseInt(scanner.nextLine());
            System.out.print("Nhập ID Khóa học: ");
            int cId = Integer.parseInt(scanner.nextLine());

            System.out.print("Nhập điểm số mới: ");
            double grade = Double.parseDouble(scanner.nextLine());
            if (grade < 0 || grade > 10) throw new Exception("Điểm phải từ 0 đến 10");

            manager.updateStudentGrade(sId, cId, grade);
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: Định dạng số không hợp lệ.");
        } catch (Exception e) {
            System.out.println("Lỗi nhập liệu: " + e.getMessage());
        }
    }
}