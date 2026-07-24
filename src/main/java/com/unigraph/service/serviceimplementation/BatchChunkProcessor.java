package com.unigraph.service.serviceimplementation;

import com.unigraph.dto.*;
import com.unigraph.model.Student;
import com.unigraph.repository.repository.CourseRepository;
import com.unigraph.repository.repository.EnrollmentRepository;
import com.unigraph.repository.repository.StudentRepository;
import com.unigraph.service.service.GeoResult;
import com.unigraph.service.service.GeoValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BatchChunkProcessor {

    private static final Logger log = LoggerFactory.getLogger(BatchChunkProcessor.class);

    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollRepo;
    private final CourseRepository courseRepo;
    private final GeoValidationService geoValidationService;

    public BatchChunkProcessor(StudentRepository studentRepo, EnrollmentRepository enrollRepo,
                               CourseRepository courseRepo, GeoValidationService geoValidationService) {
        this.studentRepo = studentRepo;
        this.enrollRepo = enrollRepo;
        this.courseRepo = courseRepo;
        this.geoValidationService = geoValidationService;
    }

    /**
     * Processes one chunk (up to 50 rows) as a single DB transaction.
     * Each row's own try/catch means a bad row is recorded as a failure
     * WITHOUT throwing — so it never triggers a rollback of the other
     * successful rows in the same chunk. The transaction only rolls back
     * on a genuine unexpected failure (e.g. DB connection lost).
     */
    @Transactional
    public List<ChunkRowOutcome> processChunk(List<CsvStudentRow> chunk) {
        List<ChunkRowOutcome> outcomes = new ArrayList<>();
        for (CsvStudentRow row : chunk) {
            try {
                if (isBlank(row.getName()) || isBlank(row.getEmail()) || isBlank(row.getCourseName())
                        || isBlank(row.getDepartmentName())) {
                    outcomes.add(ChunkRowOutcome.failure(row.getRowNumber(), row.getEmail(),
                            "Missing required field (name, email, courseName, departmentName are all required)"));
                    continue;
                }
                CourseLookupResult course = courseRepo.findCourseByNameAndDepartment(
                        row.getCourseName(), row.getDepartmentName());
                if (course == null) {
                    outcomes.add(ChunkRowOutcome.failure(row.getRowNumber(), row.getEmail(),
                            "No course '" + row.getCourseName() + "' found in department '" + row.getDepartmentName() + "'"));
                    continue;
                }
                Student student = studentRepo.findByEmail(row.getEmail());
                if (student == null) {
                    student = new Student();
                    student.setName(row.getName());
                    student.setEmail(row.getEmail());
                    student.setMobileNumber(row.getMobileNumber());
                    student.setCity(row.getCity());

                    GeoResult geo = geoValidationService.validateAndExtract(row.getCity());
                    student.setRegion(geo.getRegion());
                    student.setLat(geo.getLat());
                    student.setLon(geo.getLon());

                    Long generatedId = studentRepo.save(student);
                    student.setId(generatedId);
                    log.info("Row {}: created new student id={} email={}", row.getRowNumber(), generatedId, row.getEmail());
                }
                if (enrollRepo.existsByStudentAndCourse(student.getId(), course.getCourseId())) {
                    outcomes.add(ChunkRowOutcome.failure(row.getRowNumber(), row.getEmail(),
                            "Student already enrolled in this course — skipped"));
                    continue;
                }
                enrollRepo.enroll(student.getId(), course.getCourseId());
                outcomes.add(ChunkRowOutcome.success(row.getRowNumber(), row.getEmail()));
            } catch (Exception e) {
                log.error("Row {} failed: {}", row.getRowNumber(), e.getMessage(), e);
                outcomes.add(ChunkRowOutcome.failure(row.getRowNumber(), row.getEmail(), "Failed: " + e.getMessage()));
            }
        }
        return outcomes;
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}