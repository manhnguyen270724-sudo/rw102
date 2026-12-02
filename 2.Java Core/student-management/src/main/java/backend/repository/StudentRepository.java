package backend.repository;

import entity.Student;
import utils.DatabaseUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository implements IStudentRepository {
    @Override
    public List<Student> findAllStudents() {
        String sql = "SELECT s.student_id, s.full_name, s.email, s.date_of_birth, s.major_id, m.major_name " +
                "FROM Student s LEFT JOIN Major m ON s.major_id = m.major_id ORDER BY s.student_id";
        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Student student = new Student();
                student.setStudentId(resultSet.getInt("student_id"));
                student.setFullName(resultSet.getString("full_name"));
                student.setEmail(resultSet.getString("email"));
                java.sql.Date date = resultSet.getDate("date_of_birth");
                student.setDateOfBirth(date != null ? date.toLocalDate() : null);
                int majorId = resultSet.getInt("major_id");
                student.setMajorId(resultSet.wasNull() ? null : majorId);
                student.setMajorName(resultSet.getString("major_name"));
                students.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM Student WHERE email = ? LIMIT 1";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean existsByStudentId(int studentId) {
        String sql = "SELECT 1 FROM Student WHERE student_id = ? LIMIT 1";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean existsByMajorId(int majorId) {
        String sql = "SELECT 1 FROM Major WHERE major_id = ? LIMIT 1";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, majorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public int insertStudent(Student student) {
        String sql = "INSERT INTO Student (full_name, email, date_of_birth, major_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getFullName());
            statement.setString(2, student.getEmail());
            if (student.getDateOfBirth() != null) {
                statement.setDate(3, java.sql.Date.valueOf(student.getDateOfBirth()));
            } else {
                statement.setNull(3, java.sql.Types.DATE);
            }
            if (student.getMajorId() != null) {
                statement.setInt(4, student.getMajorId());
            } else {
                statement.setNull(4, java.sql.Types.INTEGER);
            }
            return statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int updateMajorByStudentId(int studentId, int majorId) {
        String sql = "UPDATE Student SET major_id = ? WHERE student_id = ?";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, majorId);
            statement.setInt(2, studentId);
            return statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int deleteById(int studentId) {
        String sql = "DELETE FROM Student WHERE student_id = ?";
        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            return statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public List<Student> findByMajorName(String majorName) {
        String sql = "SELECT s.student_id, s.full_name, s.email, s.date_of_birth, s.major_id, m.major_name " +
                "FROM Student s LEFT JOIN Major m ON s.major_id = m.major_id " +
                "WHERE LOWER(m.major_name) LIKE LOWER(?) ORDER BY s.student_id";
        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + majorName + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Student student = new Student();
                    student.setStudentId(resultSet.getInt("student_id"));
                    student.setFullName(resultSet.getString("full_name"));
                    student.setEmail(resultSet.getString("email"));
                    java.sql.Date date = resultSet.getDate("date_of_birth");
                    student.setDateOfBirth(date != null ? date.toLocalDate() : null);
                    int majorId = resultSet.getInt("major_id");
                    student.setMajorId(resultSet.wasNull() ? null : majorId);
                    student.setMajorName(resultSet.getString("major_name"));
                    students.add(student);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }
}
