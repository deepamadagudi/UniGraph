package com.unigraph.repository.repositoryimplementation;

import com.unigraph.model.Course;
import com.unigraph.repository.repository.CourseRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class CourseRepositoryimpl implements CourseRepository {

    private final JdbcTemplate jdbc;

    public CourseRepositoryimpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Course> rowMapper = (rs, rowNum) -> new Course(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getInt("credits"),
            rs.getInt("capacity"),
            rs.getLong("dept_id")
    );

    // SELECT all
    @Override
    public List<Course> findAll() {
        return jdbc.query(
                "SELECT * FROM courses",
                rowMapper
        );
    }

    // SELECT one by id
    @Override
    public Course findById(Long id) {
        return jdbc.queryForObject(
                "SELECT * FROM courses WHERE id = ?",
                rowMapper, id
        );
    }

    // INSERT
//    public int save(Course c) {
//        return jdbc.update(
//                "INSERT INTO courses (name, credits, capacity, dept_id) VALUES (?, ?, ?, ?)",
//                c.getName(), c.getCredits(), c.getCapacity(), c.getDeptId()
//        );
//    }
    @Override
    public Long save(Course c) {

        String sql =
                "INSERT INTO courses (name, credits, capacity, dept_id) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {

            PreparedStatement ps =
                    connection.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            ps.setString(1, c.getName());
            ps.setInt(2, c.getCredits());
            ps.setInt(3, c.getCapacity());
            ps.setLong(4, c.getDeptId());

            return ps;

        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    // UPDATE
    @Override
    public int update(Long id, Course c) {
        return jdbc.update(
                "UPDATE courses SET name = ?, credits = ?, capacity = ?, dept_id = ? WHERE id = ?",
                c.getName(), c.getCredits(), c.getCapacity(), c.getDeptId(), id
        );
    }

    // DELETE — remove enrollments first, then the course
    @Override
    public int deleteById(Long id) {
        jdbc.update(
                "DELETE FROM enrollments WHERE course_id = ?", id
        );
        return jdbc.update(
                "DELETE FROM courses WHERE id = ?", id
        );
    }

    @Override
    public int countEnrollments(Long courseId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE course_id = ?",
                Integer.class, courseId
        );
    }
}