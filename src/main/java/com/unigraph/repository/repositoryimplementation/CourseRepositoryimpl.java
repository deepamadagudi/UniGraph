package com.unigraph.repository.repositoryimplementation;

import com.unigraph.dto.CourseLookupResult;
import com.unigraph.mapper.CourseRowMapper;
import com.unigraph.model.Course;
import com.unigraph.repository.repository.CourseRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class CourseRepositoryimpl implements CourseRepository {

    private static final Logger log = LoggerFactory.getLogger(CourseRepositoryimpl.class);
    private final JdbcTemplate jdbc;
    private final CourseRowMapper rowMapper;

    public CourseRepositoryimpl(JdbcTemplate jdbc, CourseRowMapper rowMapper) {
        this.jdbc = jdbc;this.rowMapper = rowMapper;
    }

    @Override
    public List<Course> findAll() {
        log.info("Fetching all courses from database");
        return jdbc.query( "SELECT id, name, credits, capacity, dept_id,professor_id, suggested_isbn, cover_url FROM courses", rowMapper);
    }

    @Override
    public Course findById(Long id) {
        log.info("Fetching course with id: {}", id);
        return jdbc.queryForObject("SELECT id, name, credits, capacity, dept_id,professor_id, suggested_isbn, cover_url FROM courses WHERE id = ?",
                rowMapper, id);
    }

    @Override
    public Long save(Course c) {
        log.info("Creating new course: {}", c.getName());
        String sql = "INSERT INTO courses (name, credits, capacity, dept_id, professor_id, " +
        "suggested_isbn, cover_url) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {PreparedStatement ps =
            connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, c.getName());
            ps.setInt(2, c.getCredits());
            ps.setInt(3, c.getCapacity());
            ps.setLong(4, c.getDeptId());
            ps.setLong(5, c.getProfessorId());
            ps.setString(6, c.getSuggestedIsbn());
            ps.setString(7, c.getCoverUrl());
            return ps;
        }, keyHolder);
        Long generatedId = keyHolder.getKey().longValue();
        log.info("Course created successfully with id: {}", generatedId);
        return generatedId;
    }

    @Override
    public int update(Long id, Course c) {
        log.info("Updating course with id: {}", id);
        return jdbc.update(
                "UPDATE courses SET name = ?, credits = ?, capacity = ?, dept_id = ?, professor_id=? WHERE id = ?",
                c.getName(), c.getCredits(), c.getCapacity(), c.getDeptId(),c.getProfessorId(), id);
    }

    @Override
    public int deleteById(Long id) {
        log.info("Deleting course with id: {}", id);
        jdbc.update("DELETE FROM enrollments WHERE course_id = ?", id);
        return jdbc.update("DELETE FROM courses WHERE id = ?", id);
    }

    @Override
    public List<Course> findCoursesByStudentId(Long studentId) {
        log.info("Fetching courses for studentId: {}", studentId);
        return jdbc.query(
                "SELECT c.id, c.name, c.credits, c.capacity, c.dept_id, c.professor_id, c.suggested_isbn, c.cover_url " +
                        "FROM courses c JOIN departments d ON c.dept_id = d.id JOIN enrollments e ON c.id = e.course_id WHERE e.student_id = ?",
                rowMapper, studentId);
    }

    @Override
    public int deleteByDepartmentId(Long deptId) {
        return jdbc.update("DELETE FROM courses WHERE dept_id = ?", deptId);
    }

    @Override
    public int countEnrollments(Long courseId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE course_id = ?",
                Integer.class, courseId);
    }

    @Override
    public int updateEnrichment(Long courseId, String isbn, String coverUrl) {
        log.info("Updating enrichment for courseId: {}", courseId);
        return jdbc.update(
                "UPDATE courses SET suggested_isbn = ?, cover_url = ? WHERE id = ?",
                isbn, coverUrl, courseId);

    }

    @Override
    public CourseLookupResult findCourseByNameAndDepartment(String courseName, String departmentName) {
        String sql = """
        SELECT c.id AS course_id, c.credits AS credits, d.name AS department_name
        FROM courses c
        JOIN departments d ON d.id = c.dept_id
        WHERE c.name = ? AND d.name = ?
        ORDER BY c.id ASC
        """;
        List<CourseLookupResult> matches = jdbc.query(sql, (rs, rowNum) -> new CourseLookupResult(
                rs.getLong("course_id"), rs.getInt("credits"), rs.getString("department_name")
        ), courseName, departmentName);
        if (matches.isEmpty()) return null;
        if (matches.size() > 1) {
            log.warn("Ambiguous match: {} courses named '{}' in department '{}' — using lowest id ({})",
                    matches.size(), courseName, departmentName, matches.get(0).getCourseId());
        }
        return matches.get(0);
    }
}