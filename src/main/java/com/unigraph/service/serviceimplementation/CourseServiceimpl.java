package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.repository.repositoryimplementation.CourseRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.ProfessorRepositoryImpl;
import com.unigraph.service.CourseEnrichmentTask;
import com.unigraph.service.service.CourseEnrichmentResult;
import com.unigraph.service.service.CourseService;
import com.unigraph.service.service.OpenLibraryService;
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
    private final ProfessorRepositoryImpl professorRepo;
    private final OpenLibraryService openLibraryService;
    private final CourseEnrichmentTask enrichmentTask;

    public CourseServiceimpl(CourseRepositoryimpl courseRepo, DepartmentRepositoryimpl deptRepo, MessageSource messageSource, ProfessorRepositoryImpl professorRepo, OpenLibraryService openLibraryService, CourseEnrichmentTask enrichmentTask) {
        this.courseRepo = courseRepo;
        this.deptRepo   = deptRepo;
        this.messageSource = messageSource;
        this.professorRepo = professorRepo;
        this.openLibraryService = openLibraryService;
        this.enrichmentTask = enrichmentTask;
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
            throw new ResourceNotFoundException(messageSource.getMessage("course.create.department.not.found",
                    new Object[]{c.getDeptId()}, Locale.getDefault()  ));

        }

        try {
            professorRepo.findById(c.getProfessorId());
        } catch (EmptyResultDataAccessException e) {
            log.error("Professor not found while creating course. ProfessorId: {}", c.getProfessorId());
            throw new ResourceNotFoundException(
                    "Professor not found with id: " + c.getProfessorId());
        }
        Long courseId = courseRepo.save(c);
        log.info("Course saved with id: {} — enrichment starting in background", courseId);
        // ── Fire and forget — runs in background thread ──
        enrichmentTask.enrichAsync(courseId, c.getName());
        // Return instantly — don't wait for OpenLibrary
        return new ApiResponse(
                Map.of(
                        "courseId", courseId,
                        "enrichmentStatus", "pending — ISBN and cover will be updated shortly"
                ),
                messageSource.getMessage("course.created", null, Locale.getDefault()),
                201
        );
//        log.info("Fetching enrichment data from OpenLibrary for: {}", c.getName());
//        CourseEnrichmentResult enrichment = openLibraryService.enrichCourse(c.getName());
//        c.setSuggestedIsbn(enrichment.getIsbn());
//        c.setCoverUrl(enrichment.getCoverUrl());
//        log.info("Enrichment complete — ISBN: {}, CoverUrl: {}", enrichment.getIsbn(), enrichment.getCoverUrl());
//
//        Long courseId = courseRepo.save(c);
//        log.info("Course created successfully with id: {}", courseId);
//        return new ApiResponse(
//                Map.of("courseId", courseId,
//                "suggestedIsbn", enrichment.getIsbn()   != null ? enrichment.getIsbn()   : "Not found",
//                "coverUrl",      enrichment.getCoverUrl() != null ? enrichment.getCoverUrl() : "Not found"),
//                messageSource.getMessage("course.created", null, Locale.getDefault()), 201);
    }

    public String update(Long id, Course c) {
        log.info("Updating course with id: {}", id);
        getById(id);//
        courseRepo.update(id, c);
        professorRepo.findById(c.getProfessorId());
        log.info("Course updated successfully with id: {}", id);
        return messageSource.getMessage("course.updated", null, Locale.getDefault());
    }

    public String delete(Long id) {
        log.info("Deleting course with id: {}", id);
        getById(id);//dead code
        courseRepo.deleteById(id);
        log.info("Course deleted successfully with id: {}", id);
        return messageSource.getMessage("course.deleted", null, Locale.getDefault());
    }

    @Override
    public List<Course> getFullCourses() {
        return courseRepo.findAll()
                .stream()
                .filter(course ->
                        courseRepo.countEnrollments(course.getId()) >= course.getCapacity()).toList();
    }

}