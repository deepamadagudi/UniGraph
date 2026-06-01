package com.unigraph.repository.repositoryimplementation;

import com.unigraph.model.Student;
import com.unigraph.repository.repository.StudentRepository;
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

    private final JdbcTemplate jdbc;

    public StudentRepositoryimpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Student> rowMapper = (rs, rowNum) -> new Student(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email")
    );

    // SELECT all
    public List<Student> findAll() {
        return jdbc.query(
                "SELECT * FROM students",
                rowMapper
        );
    }

    // SELECT one by id
    public Student findById(Long id) {
        return jdbc.queryForObject(
                "SELECT * FROM students WHERE id = ?",
                rowMapper, id
        );
    }

    // INSERT
//    public int save(Student s) {
//        return jdbc.update(
//                "INSERT INTO students (name, email) VALUES (?, ?)",
//                s.getName(), s.getEmail()
//        );
//    }
    public Long save(Student s) {

        String sql =
                "INSERT INTO students (name, email) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {

            PreparedStatement ps =
                    connection.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());

            return ps;

        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    // UPDATE
    public int update(Long id, Student s) {
        return jdbc.update(
                "UPDATE students SET name = ?, email = ? WHERE id = ?",
                s.getName(), s.getEmail(), id
        );
    }

    // DELETE — remove enrollments first, then the student
    public int deleteById(Long id) {
        jdbc.update(
                "DELETE FROM enrollments WHERE student_id = ?", id
        );
        return jdbc.update(
                "DELETE FROM students WHERE id = ?", id
        );
    }
}