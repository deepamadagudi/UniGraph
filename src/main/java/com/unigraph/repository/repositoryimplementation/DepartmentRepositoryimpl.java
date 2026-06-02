package com.unigraph.repository.repositoryimplementation;

import com.unigraph.model.Department;
import com.unigraph.repository.repository.DepartmentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class DepartmentRepositoryimpl implements DepartmentRepository {

    private static final Logger log = LoggerFactory.getLogger(DepartmentRepositoryimpl.class);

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

    @Override
    public List<Department> findAll() {
        log.info("Fetching all departments from database");
        return jdbc.query("SELECT * FROM departments", rowMapper);
    }

    @Override
    public Department findById(Long id) {
        log.info("Fetching department with id: {}", id);
        return jdbc.queryForObject("SELECT * FROM departments WHERE id = ?", rowMapper, id);
    }

    @Override
    public Long save(Department d) {
        log.info("Creating department: {}", d.getName());
        Long result = (long) jdbc.update("INSERT INTO departments (name, head) VALUES (?, ?)", d.getName(), d.getHead());
        log.info("Department created successfully");
        return result;
    }

    @Override
    public int update(Long id, Department d) {
        log.info("Updating department with id: {}", id);
        return jdbc.update("UPDATE departments SET name = ?, head = ? WHERE id = ?", d.getName(), d.getHead(), id);
    }

    @Override
    public int deleteById(Long id) {
        log.info("Deleting department with id: {}", id);
        //Use transtion here @ transactinal : where and when
        jdbc.update("DELETE FROM enrollments WHERE course_id IN " + "(SELECT id FROM courses WHERE dept_id = ?)", id);
        jdbc.update("DELETE FROM courses WHERE dept_id = ?", id);
        return jdbc.update("DELETE FROM departments WHERE id = ?", id);
    }
}