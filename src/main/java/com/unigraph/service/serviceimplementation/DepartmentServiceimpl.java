package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.model.Department;
import com.unigraph.model.Student;
import com.unigraph.model.report.CourseEnrollmentReport;
import com.unigraph.model.report.DepartmentReport;
import com.unigraph.model.report.DepartmentReportSummary;
import com.unigraph.repository.repositoryimplementation.CourseRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.EnrollmentRepositoryimpl;
import com.unigraph.service.service.DepartmentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentServiceimpl implements DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentServiceimpl.class);
    private final DepartmentRepositoryimpl repo;
    private final MessageSource messageSource;
    private final DepartmentRepositoryimpl departmentRepo;
    private final CourseRepositoryimpl courseRepo;
    private final EnrollmentRepositoryimpl enrollmentRepo;

    public DepartmentServiceimpl(DepartmentRepositoryimpl repo, MessageSource messageSource, DepartmentRepositoryimpl departmentRepo, CourseRepositoryimpl courseRepo, EnrollmentRepositoryimpl enrollmentRepo) {
        this.repo = repo;
        this.messageSource = messageSource;
        this.departmentRepo = departmentRepo;
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    public List<Department> getAll() {
        log.info("Fetching all departments");
        return repo.findAll();
    }

    public Department getById(Long id) {
        log.info("Fetching department with id: {}", id);
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {log.error("Department not found with id: {}", id);
            throw new ResourceNotFoundException(
                    messageSource.getMessage("department.not.found", new Object[]{id}, Locale.getDefault()));
        }
    }

    public ApiResponse create(Department d) {
        log.info("Creating department with name: {}", d.getName());
        Long deptId = repo.save(d);
        log.info("Department created successfully with id: {}", deptId);
        return new ApiResponse(Map.of("departmentId", deptId),
                messageSource.getMessage("department.created", null, Locale.getDefault()), 201
        );
    }

    public String update(Long id, Department d) {
        log.info("Updating department with id: {}", id);
        getById(id); // throws if not found
        repo.update(id, d);
        log.info("Department updated successfully with id: {}", id);
        return messageSource.getMessage("department.updated", null, Locale.getDefault());
    }

    @Transactional
    public String delete(Long id) {
        log.info("Deleting department with id: {}", id);
        getById(id);
//        enrollmentRepo.deleteByDepartmentId(id);
//        courseRepo.deleteByDepartmentId(id);
//        departmentRepo.deleteById(id);
        repo.deleteDepartment(id);
        log.info("Department deleted successfully with id: {}", id);
        return messageSource.getMessage("department.deleted", null, Locale.getDefault());
    }

    @Override
    public DepartmentReport getDepartmentReportById(Long deptId) {
        log.info("Building report for deptId: {}", deptId);
        Department dept;
        try {
            dept = repo.findById(deptId);
        } catch (EmptyResultDataAccessException e) {
            log.warn("Department not found: {}", deptId);
            throw new ResourceNotFoundException("Department not found with id: " + deptId);
        }
        return buildDepartmentReport(dept);
    }

    // ── all departments report
    @Override
    public DepartmentReportSummary getAllDepartmentReports() {
        log.info("Building report for all departments");
        List<Department> departments = repo.findAll();
        List<DepartmentReport> reports = departments.stream()
                .map(this::buildDepartmentReport)
                .collect(Collectors.toList());
        return new DepartmentReportSummary(reports);
    }

    private DepartmentReport buildDepartmentReport(Department dept) {
        List<Course> courses = departmentRepo.findCoursesByDeptId(dept.getId());
        List<CourseEnrollmentReport> courseReports = courses.stream().map(course -> {
            List<Student> students = departmentRepo.findStudentsByCourseId(course.getId());
            int enrolledCount = departmentRepo.countEnrollmentsByCourseId(course.getId());
            return new CourseEnrollmentReport(
                    course.getId(),
                    course.getName(),
                    course.getCredits(),
                    course.getCapacity(),
                    enrolledCount,
                    students);}).collect(Collectors.toList());

        return new DepartmentReport(
                dept.getId(),
                dept.getName(),
                dept.getHead(),
                courseReports);
    }
}