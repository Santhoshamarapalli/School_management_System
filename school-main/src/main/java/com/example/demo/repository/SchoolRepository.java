package com.example.demo.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Principal;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;

@Repository
public class SchoolRepository {

    private static final Logger logger = LoggerFactory.getLogger(SchoolRepository.class);

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }

    // ------------------------ Student operations ------------------------

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM student";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                students.add(mapResultSetToStudent(resultSet));
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching students from database", e);
        }
        return students;
    }

    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM student WHERE name LIKE ? OR email LIKE ? OR studentclass LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    students.add(mapResultSetToStudent(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error searching students in database", e);
        }
        return students;
    }

    public boolean studentEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) as count FROM student WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error checking student email", e);
        }
        return false;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO student (name, email, mobile, studentclass) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail().trim());
            statement.setString(3, student.getMobile());
            statement.setString(4, student.getStudentClass());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("❌ Error adding student to database", e);
            return false;
        }
    }

    public Student getStudentById(Long id) {
        Student student = null;
        String sql = "SELECT * FROM student WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    student = mapResultSetToStudent(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching student by ID", e);
        }
        return student;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE student SET name=?, email=?, mobile=?, studentclass=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getMobile());
            statement.setString(4, student.getStudentClass());
            statement.setLong(5, student.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error updating student", e);
            return false;
        }
    }

    public boolean deleteStudent(Long id) {
        String sql = "DELETE FROM student WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error deleting student", e);
            return false;
        }
    }

    // ------------------------ Teacher operations ------------------------

    public List<Teacher> getAllTeachers() {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT * FROM teacher";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                teachers.add(mapResultSetToTeacher(resultSet));
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching teachers from database", e);
        }
        return teachers;
    }

    public List<Teacher> searchTeachers(String keyword) {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT * FROM teacher WHERE name LIKE ? OR email LIKE ? OR subjects LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    teachers.add(mapResultSetToTeacher(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error searching teachers in database", e);
        }
        return teachers;
    }

    public boolean teacherEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) as count FROM teacher WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error checking teacher email", e);
        }
        return false;
    }

    public boolean addTeacher(Teacher teacher) {
        String sql = "INSERT INTO teacher (name, email, mobile, subjects) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, teacher.getName());
            statement.setString(2, teacher.getEmail().trim());
            statement.setString(3, teacher.getMobile());
            statement.setString(4, teacher.getSubjects());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("❌ Error adding teacher to database", e);
            return false;
        }
    }

    public Teacher getTeacherById(Long id) {
        Teacher teacher = null;
        String sql = "SELECT * FROM teacher WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    teacher = mapResultSetToTeacher(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching teacher by ID", e);
        }
        return teacher;
    }

    public boolean updateTeacher(Teacher teacher) {
        String sql = "UPDATE teacher SET name=?, email=?, mobile=?, subjects=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, teacher.getName());
            statement.setString(2, teacher.getEmail());
            statement.setString(3, teacher.getMobile());
            statement.setString(4, teacher.getSubjects());
            statement.setLong(5, teacher.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error updating teacher", e);
            return false;
        }
    }

    public boolean deleteTeacher(Long id) {
        String sql = "DELETE FROM teacher WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error deleting teacher", e);
            return false;
        }
    }

    // ------------------------ Principal operations ------------------------

    public List<Principal> getAllPrincipals() {
        List<Principal> principals = new ArrayList<>();
        String sql = "SELECT * FROM principal";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                principals.add(mapResultSetToPrincipal(resultSet));
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching principals from database", e);
        }
        return principals;
    }

    public boolean principalEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) as count FROM principal WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error checking principal email", e);
        }
        return false;
    }

    public boolean addPrincipal(Principal principal) {
        String sql = "INSERT INTO principal (name, email, mobile, role, password) VALUES (?, ?, ?, ?, SHA2(?,256))";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, principal.getName());
            statement.setString(2, principal.getEmail());
            statement.setString(3, principal.getMobile());
            statement.setString(4, principal.getRole() != null ? principal.getRole() : "admin");
            statement.setString(5, principal.getPassword());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("❌ Error adding principal to database", e);
            return false;
        }
    }

    public Principal getPrincipalById(Long id) {
        Principal principal = null;
        String sql = "SELECT * FROM principal WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    principal = mapResultSetToPrincipal(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error fetching principal by ID", e);
        }
        return principal;
    }

    public boolean updatePrincipal(Principal principal) {
        String sql = "UPDATE principal SET name=?, email=?, mobile=?, role=?, password=SHA2(?,256) WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, principal.getName());
            statement.setString(2, principal.getEmail());
            statement.setString(3, principal.getMobile());
            statement.setString(4, principal.getRole());
            statement.setString(5, principal.getPassword());
            statement.setLong(6, principal.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error updating principal", e);
            return false;
        }
    }

    public boolean deletePrincipal(Long id) {
        String sql = "DELETE FROM principal WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("❌ Error deleting principal", e);
            return false;
        }
    }

    public Principal authenticatePrincipal(String email, String password) {
        String sql = "SELECT * FROM principal WHERE email = ? AND password = SHA2(?,256) LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPrincipal(resultSet);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error during principal authentication", e);
        }
        return null;
    }

    // ------------------------ ResultSet mapping ------------------------

    private Student mapResultSetToStudent(ResultSet resultSet) throws SQLException {
        Student student = new Student();
        student.setId(resultSet.getLong("id"));
        student.setName(resultSet.getString("name"));
        student.setEmail(resultSet.getString("email"));
        student.setMobile(resultSet.getString("mobile"));
        student.setStudentClass(resultSet.getString("studentclass"));
        return student;
    }

    private Teacher mapResultSetToTeacher(ResultSet resultSet) throws SQLException {
        Teacher teacher = new Teacher();
        teacher.setId(resultSet.getLong("id"));
        teacher.setName(resultSet.getString("name"));
        teacher.setEmail(resultSet.getString("email"));
        teacher.setMobile(resultSet.getString("mobile"));
        teacher.setSubjects(resultSet.getString("subjects"));
        return teacher;
    }

    private Principal mapResultSetToPrincipal(ResultSet resultSet) throws SQLException {
        Principal principal = new Principal();
        principal.setId(resultSet.getLong("id"));
        principal.setName(resultSet.getString("name"));
        principal.setEmail(resultSet.getString("email"));
        principal.setMobile(resultSet.getString("mobile"));
        principal.setRole(resultSet.getString("role"));
        try {
            principal.setPassword(resultSet.getString("password"));
        } catch (SQLException ignored) {
            // password may not be available in some queries
        }
        return principal;
    }
}
