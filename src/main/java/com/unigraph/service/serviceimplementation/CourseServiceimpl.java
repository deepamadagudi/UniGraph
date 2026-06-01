package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.repository.repositoryimplementation.CourseRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.service.service.CourseService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
    public class CourseServiceimpl implements CourseService {
    private static final Logger log = LoggerFactory.getLogger(CourseServiceimpl.class);
    private final CourseRepositoryimpl courseRepo;
    private final DepartmentRepositoryimpl deptRepo;

    public CourseServiceimpl(CourseRepositoryimpl courseRepo, DepartmentRepositoryimpl deptRepo) {
        this.courseRepo = courseRepo;
        this.deptRepo   = deptRepo;
    }

    public List<Course> getAll() {
        log.info("Fetching all courses");
        return courseRepo.findAll();
    }

//    public Course getById(Long id) {
//        try {
//            return courseRepo.findById(id);
//        } catch (EmptyResultDataAccessException e) {
//            throw new ResourceNotFoundException(
//                    "Course not found with id: " + id
//            );
//        }
//    }
public Course getById(Long id) {
    log.info("Fetching course with id: {}", id);
    Course course = courseRepo.findById(id);
    if (course == null) {
        log.error("Course not found with id: {}", id);
        throw new ResourceNotFoundException("Course not found with id: " + id);
    }
    log.info("Course fetched successfully with id: {}", id);
    return course;
}

    public ApiResponse create(Course c) {
        // Validate that the department exists before creating the course
        try {
            deptRepo.findById(c.getDeptId());
        } catch (EmptyResultDataAccessException e) {
            log.error("Department not found while creating course. DeptId: {}", c.getDeptId());
            throw new ResourceNotFoundException(
                    "Cannot create course — department not found with id: " + c.getDeptId());
        }
        Long courseId = courseRepo.save(c);
        log.info(
                "Course created successfully with id: {}", courseId);
//        return "Course created successfully.";
        return new ApiResponse(
                Map.of("courseId", courseId),
                "Course created successfully.",
                201
        );
    }

    public String update(Long id, Course c) {
        log.info("Updating course with id: {}", id);
        getById(id);
        courseRepo.update(id, c);
        log.info("Course updated successfully with id: {}", id);
        return "Course updated successfully.";
    }

//    public String delete(Long id) {
//        int a;
//
//    //getById(id); // throws if course not found
//        a= courseRepo.deleteById(id);
//
//        return "Course deleted successfully.";
//    }

public String delete(Long id) {
    log.info("Deleting course with id: {}", id);
    getById(id);
    courseRepo.deleteById(id);
    log.info("Course deleted successfully with id: {}", id);
    return "Course deleted successfully.";
}
}