package com.unigraph.repository.repositoryimplementation;

import com.unigraph.mapper.StudentRowMapper;
import com.unigraph.model.Student;
import com.unigraph.repository.repository.StudentRepository;
import com.unigraph.service.serviceimplementation.CourseServiceimpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class StudentRepositoryimpl implements StudentRepository {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceimpl.class);
    private final JdbcTemplate jdbc;
    private final StudentRowMapper rowMapper;

    public StudentRepositoryimpl(JdbcTemplate jdbc,StudentRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    // SELECT all
    @Override
    public List<Student> findAll() {
        return jdbc.query( "SELECT id, name, email, " +
                        "mobile_number, parent_mobile_number,city, region, lat, lon " +
                        "FROM students",
                rowMapper);
    }

    // SELECT one by id
    @Override
    public Student findById(Long id) {
        return jdbc.queryForObject(
                "SELECT id, name, email, " +
                        "mobile_number, parent_mobile_number,city, region, lat, lon " +
                        "FROM students WHERE id = ?",
                rowMapper, id);
    }
//
//     @Override
//     public Long save(Student s) {
//            String sql = "INSERT INTO students (name, email) VALUES (?, ?)";
//            KeyHolder keyHolder = new GeneratedKeyHolder();
//            jdbc.update(connection -> {
//                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
//                ps.setString(1, s.getName());
//                ps.setString(2, s.getEmail());
//                return ps;
//            }, keyHolder);
//            return keyHolder.getKey().longValue();
//        }
//
//    @Override
//    public int update(Long id, Student s) {
//        return jdbc.update("UPDATE students SET name = ?, email = ? WHERE id = ?", s.getName(), s.getEmail(), id);
//    }


    @Override
    public Long save(Student s) {
        log.info("Creating student: {}", s.getEmail());
        String sql =
                "INSERT INTO students (name, email, mobile_number, parent_mobile_number, " +
                        "city, region, lat, lon) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getMobileNumber());
            ps.setString(4, s.getParentMobileNumber());
            ps.setString(5, s.getCity());
            ps.setString(6, s.getRegion());
            ps.setObject(7, s.getLat());
            ps.setObject(8, s.getLon());
            return ps;
        }, keyHolder);
        Long generatedId = keyHolder.getKey().longValue();
        log.info("Student created with id: {}", generatedId);
        return generatedId;
    }

    @Override
    public int update(Long id, Student s) {
        log.info("Updating student with id: {}", id);
        return jdbc.update(
                "UPDATE students SET name = ?, email = ?, " +
                        "mobile_number = ?, parent_mobile_number = ? WHERE id = ?",
                s.getName(), s.getEmail(),
                s.getMobileNumber(), s.getParentMobileNumber(), id
        );
    }

    // DELETE — remove enrollments first, then the student
    @Override
    public int deleteById(Long id) {
        jdbc.update("DELETE FROM enrollments WHERE student_id = ?", id);
        return jdbc.update("DELETE FROM students WHERE id = ?", id);
    }

    @Override
    public Student findByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email = ?";
        List<Student> matches = jdbc.query(sql, rowMapper, email); // reuse whatever RowMapper your existing findById/findAll use
        return matches.isEmpty() ? null : matches.get(0);
    }
}