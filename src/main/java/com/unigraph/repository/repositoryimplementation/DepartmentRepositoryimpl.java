package com.unigraph.repository.repositoryimplementation;

import com.unigraph.mapper.CourseRowMapper;
import com.unigraph.mapper.DepartmentRowMapper;
import com.unigraph.mapper.StudentRowMapper;
import com.unigraph.model.Course;
import com.unigraph.model.Department;
import com.unigraph.model.Student;
import com.unigraph.repository.repository.DepartmentRepository;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.CallableStatement;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class DepartmentRepositoryimpl implements DepartmentRepository {

    private static final Logger log = LoggerFactory.getLogger(DepartmentRepositoryimpl.class);

    private final JdbcTemplate jdbc;
    //private final CourseRowMapper rowMapper;
    private final DepartmentRowMapper rowMapper;
    private final CourseRowMapper  courseRowMapper;   // ← Course mapper
    private final StudentRowMapper studentRowMapper;

    // Spring injects JdbcTemplate automatically via constructor injection
    public DepartmentRepositoryimpl(JdbcTemplate jdbc, DepartmentRowMapper rowMapper, CourseRowMapper courseRowMapper, StudentRowMapper studentRowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
        this.courseRowMapper = courseRowMapper;
        this.studentRowMapper = studentRowMapper;
    }

    @Override
    public List<Department> findAll() {
        log.info("Fetching all departments from database");
        return jdbc.query( "SELECT id, name, head FROM departments", rowMapper);
    }

    @Override
    public Department findById(Long id) {
        log.info("Fetching department with id: {}", id);
        return jdbc.queryForObject( "SELECT id, name, head FROM departments WHERE id = ?", rowMapper, id);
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

//    @Override
//    public int deleteById(Long id) {
//        log.info("Deleting department with id: {}", id);
//        //Use transtion here @ transactinal : where and when
//        jdbc.update("DELETE FROM enrollments WHERE course_id IN " + "(SELECT id FROM courses WHERE dept_id = ?)", id);
//        jdbc.update("DELETE FROM courses WHERE dept_id = ?", id);
//        return jdbc.update("DELETE FROM departments WHERE id = ?", id);
//    }
        @Override
        public int deleteById(Long id) {
            return jdbc.update(
                    "DELETE FROM departments WHERE id = ?",
                    id
            );
        }


    @Override
    public List<Course> findCoursesByDeptId(Long deptId) {
        log.info("Fetching courses for deptId: {}", deptId);
        log.info("DepartmentRepositoryImpl.findCoursesByDeptId() called");
        return jdbc.query(
                "SELECT id, name, credits, capacity, dept_id, professor_id, suggested_isbn, cover_url " +
                        "FROM courses WHERE dept_id = ?",
                courseRowMapper, deptId
        );
    }

    @Override
    public List<Student> findStudentsByCourseId(Long courseId) {
        log.info("Fetching students for courseId: {}", courseId);
        return jdbc.query(
                "SELECT s.id, s.name, s.email, " +
                        "s.mobile_number, s.parent_mobile_number, " +
                        "s.city, s.region, s.lat, s.lon " +
                        "FROM students s " +
                        "JOIN enrollments e ON s.id = e.student_id " +
                        "WHERE e.course_id = ?",
                studentRowMapper,
                courseId
        );
    }
//
//    @Override
//    public List<Student> findStudentsByCourseId(Long courseId) {
//        log.info("Fetching students for courseId: {}", courseId);
//        return jdbc.query(
//                "SELECT s.id, s.name, s.email, " +
//                        "s.mobile_number, s.parent_mobile_number " +
//                        "FROM students s " +
//                        "JOIN enrollments e ON s.id = e.student_id " +
//                        "WHERE e.course_id = ?",
//                studentRowMapper, courseId
//        );
//    }

    @Override
    public int countEnrollmentsByCourseId(Long courseId) {
        log.info("Counting enrollments for courseId: {}", courseId);
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE course_id = ?",
                Integer.class, courseId
        );
    }

    @Override
    public void deleteDepartment(Long departmentId) {
        String sql = "{CALL sp_DeleteDepartment(?)}";
        jdbc.execute(
                "{CALL sp_DeleteDepartment(?)}",
                (CallableStatementCallback<Void>) cs -> {
                    cs.setLong(1, departmentId);
                    cs.execute();
                    return null;
                }
        );
    }
}