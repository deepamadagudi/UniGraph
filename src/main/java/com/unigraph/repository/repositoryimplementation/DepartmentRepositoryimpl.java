package com.unigraph.repository.repositoryimplementation;

import com.unigraph.model.Department;
import com.unigraph.repository.repository.DepartmentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class DepartmentRepositoryimpl implements DepartmentRepository {

    private final JdbcTemplate jdbc;

    // Spring injects JdbcTemplate automatically via constructor injection
    public DepartmentRepositoryimpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // RowMapper converts each DB row → Department object
    private RowMapper<Department> rowMapper = (rs, rowNum) -> new Department(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("head")
    );

    public List<Department> findAll() {
        return jdbc.query("SELECT * FROM departments", rowMapper);
    }

    public Department findById(Long id) {
        return jdbc.queryForObject(
                "SELECT * FROM departments WHERE id = ?",
                rowMapper, id
        );
    }

    public Long save(Department d) {
        return (long) jdbc.update(
                "INSERT INTO departments (name, head) VALUES (?, ?)",
                d.getName(), d.getHead()
        );
    }

    public int update(Long id, Department d) {
        return jdbc.update(
                "UPDATE departments SET name = ?, head = ? WHERE id = ?",
                d.getName(), d.getHead(), id
        );
    }

    // MANUAL CASCADE: delete courses first, then department
    public int deleteById(Long id) {
        jdbc.update("DELETE FROM enrollments WHERE course_id IN " +
                "(SELECT id FROM courses WHERE dept_id = ?)", id);
        jdbc.update("DELETE FROM courses WHERE dept_id = ?", id);
        return jdbc.update("DELETE FROM departments WHERE id = ?", id);
    }
}