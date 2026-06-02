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
import org.springframework.context.MessageSource;
import java.util.Locale;

@Service
    public class CourseServiceimpl implements CourseService {
    private static final Logger log = LoggerFactory.getLogger(CourseServiceimpl.class);
    private final CourseRepositoryimpl courseRepo;
    private final DepartmentRepositoryimpl deptRepo;
    private final MessageSource messageSource;

    public CourseServiceimpl(CourseRepositoryimpl courseRepo, DepartmentRepositoryimpl deptRepo, MessageSource messageSource) {
        this.courseRepo = courseRepo;
        this.deptRepo   = deptRepo;
        this.messageSource = messageSource;
    }

    public List<Course> getAll() {
        log.info(messageSource.getMessage("course.fetch.all", null, Locale.getDefault()));
        return courseRepo.findAll();
    }

    public Course getById(Long id) {
    log.info(messageSource.getMessage("course.fetch.by.id", new Object[]{id}, Locale.getDefault()));
    Course course = courseRepo.findById(id);
    if (course == null) {
        log.error("Course not found with id: {}", id);
        throw new ResourceNotFoundException("course.create.department.not.found" + id);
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
            throw new ResourceNotFoundException(messageSource.getMessage("course.create.department.not.found", new Object[]{c.getDeptId()}, Locale.getDefault()  ));
        }
        Long courseId = courseRepo.save(c);
        log.info("Course created successfully with id: {}", courseId);
        return new ApiResponse(
                Map.of("courseId", courseId),
                messageSource.getMessage("course.created", null, Locale.getDefault()), 201);
    }

    public String update(Long id, Course c) {
        log.info("Updating course with id: {}", id);
        getById(id);
        courseRepo.update(id, c);
        log.info("Course updated successfully with id: {}", id);
        return messageSource.getMessage("course.updated", null, Locale.getDefault());
    }

    public String delete(Long id) {
        log.info("Deleting course with id: {}", id);
        getById(id);
        courseRepo.deleteById(id);
        log.info("Course deleted successfully with id: {}", id);
        return messageSource.getMessage("course.deleted", null, Locale.getDefault());
    }
}