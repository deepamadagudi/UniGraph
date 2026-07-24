package com.unigraph.repository.repositoryimplementation;

import com.unigraph.mapper.EnrollmentDetailRowMapper;
import com.unigraph.model.Course;
import com.unigraph.repository.repository.EnrollmentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.unigraph.model.EnrollmentDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class EnrollmentRepositoryimpl implements EnrollmentRepository {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentRepositoryimpl.class);
    private final JdbcTemplate jdbc;
    private final EnrollmentDetailRowMapper enrollmentDetailRowMapper;

    public EnrollmentRepositoryimpl(JdbcTemplate jdbc, EnrollmentDetailRowMapper enrollmentDetailRowMapper) {
        this.jdbc = jdbc;
        this.enrollmentDetailRowMapper = enrollmentDetailRowMapper;
    }

    @Override
    public int countStudentCourses(Long studentId) {
        log.info("Counting courses for studentId: {}", studentId);
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE student_id = ?", Integer.class, studentId);
    }

    public int enroll(Long studentId, Long courseId) {
        log.info("Enrolling studentId {} into courseId {}", studentId, courseId);
        return jdbc.update(
                "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)", studentId, courseId);
    }

//    public List<EnrollmentDetail> findAllWithDetails() {
//        log.info("Fetching all enrollment details");
//        String sql = """
//        SELECT s.id AS student_id,
//               s.name AS student_name,
//               c.id AS course_id,
//               c.name AS course_name
//        FROM enrollments e
//        JOIN students s ON e.student_id = s.id
//        JOIN courses c ON e.course_id = c.id
//        """;
//
//        RowMapper<EnrollmentDetail> rm = (rs, rowNum) -> {
//            EnrollmentDetail detail = new EnrollmentDetail();
//            detail.setStudentId(rs.getLong("student_id"));
//            detail.setStudentName(rs.getString("student_name"));
//            detail.setCourseId(rs.getLong("course_id"));
//            detail.setCourseName(rs.getString("course_name"));
//            return detail;
//        };
//
//        return jdbc.query(sql, rm);
//    }

    public List<EnrollmentDetail> findAllWithDetails() {
        log.info("Fetching all enrollment details");
        String sql = """
        SELECT s.id   AS student_id,
               s.name AS student_name,
               c.id   AS course_id,
               c.name AS course_name
        FROM   enrollments e
        JOIN   students s ON e.student_id = s.id
        JOIN   courses  c ON e.course_id  = c.id
        """;
        return jdbc.query(sql, enrollmentDetailRowMapper); // ← one clean line
    }

//    public List<Course> findCoursesByStudentId(Long studentId) {
//        log.info("Fetching courses for studentId: {}", studentId);
//        String sql = """
//            SELECT c.* FROM courses c
//            JOIN enrollments e ON c.id = e.course_id
//            WHERE e.student_id = ?
//            """;// Don't use star
//
//        RowMapper<Course> rm = (rs, rn) -> new Course(
//                rs.getLong("id"), rs.getString("name"),
//                rs.getInt("credits"), rs.getInt("capacity"), rs.getLong("dept_id")
//        );
//        return jdbc.query(sql, rm, studentId);
//    }

    @Override
    public int countEnrollments(Long courseId) {
        log.info("Counting enrollments for course id: {}", courseId);
        return jdbc.queryForObject("SELECT COUNT(*) FROM enrollments WHERE course_id = ?", Integer.class, courseId);
    }

    @Override
    public int deleteByDepartmentId(Long deptId) {

        return jdbc.update(
                "DELETE FROM enrollments WHERE course_id IN " +
                        "(SELECT id FROM courses WHERE dept_id = ?)", deptId);
    }

    @Override
    public List<Course> findCoursesByStudentId(Long studentId) {
        String sql = """
    SELECT c.id,
           c.name,
           c.credits,
           c.capacity,
           c.dept_id,
           c.professor_id,
           c.suggested_isbn,
           c.cover_url
    FROM courses c
    JOIN enrollments e ON c.id = e.course_id
    WHERE e.student_id = ?
    """;
        RowMapper<Course> rm = (rs, rn) -> new Course(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getInt("credits"),
                rs.getInt("capacity"),
                rs.getLong("dept_id"),
                rs.getLong("professor_id"),
                rs.getString("suggested_isbn"),
                rs.getString("cover_url"));
        return jdbc.query(sql, rm, studentId);
    }

    @Override
    public boolean existsByStudentAndCourse(Long studentId, Long courseId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?",
                Integer.class, studentId, courseId);
        return count != null && count > 0;
    }

}