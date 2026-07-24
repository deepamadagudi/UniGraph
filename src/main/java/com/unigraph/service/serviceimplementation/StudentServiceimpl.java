package com.unigraph.service.serviceimplementation;

import com.unigraph.dto.StudentDto;
import com.unigraph.exception.InvalidCityException;
import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.mail.ReportMailService;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.model.Student;
import com.unigraph.repository.repository.EnrollmentRepository;
import com.unigraph.repository.repository.StudentRepository;
import com.unigraph.service.service.GeoResult;
import com.unigraph.service.service.GeoValidationService;
import com.unigraph.service.service.StudentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import org.springframework.context.MessageSource;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StudentServiceimpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceimpl.class);
    private final StudentRepository repo;
    private final MessageSource messageSource;
    private final EnrollmentRepository enrollRepo;
    private final GeoValidationService geoValidationService;
    private final ReportMailService reportMailService;

    public StudentServiceimpl(StudentRepository repo, MessageSource messageSource, EnrollmentRepository enrollRepo, GeoValidationService geoValidationService, ReportMailService reportMailService) {this.repo = repo;this.messageSource = messageSource;
        this.enrollRepo = enrollRepo;
        this.geoValidationService = geoValidationService;
        this.reportMailService = reportMailService;
    }

    public List<StudentDto> getAllStudentsWithCourses() {
        List<Student> students = repo.findAll();
        return students.stream()
                .map(student -> new StudentDto(
                        student.getId(),
                        student.getName(),
                        student.getEmail(),
                        student.getMobileNumber(),
                        student.getParentMobileNumber(),
                        student.getCity(),
                        student.getRegion(),
                        student.getLat(),
                        student.getLon(),
                        enrollRepo.findCoursesByStudentId(student.getId()))).toList();
    }

    public Student getById(Long id) {
        log.info("Fetching student with id: {}", id);
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            log.error("Student not found with id: {}", id);
            throw new ResourceNotFoundException(
                    messageSource.getMessage("student.not.found", new Object[]{id}, Locale.getDefault()));
        }
    }

    public ApiResponse create(Student s) {
        log.info("Creating student with email: {}", s.getEmail());
        if (s.getCity() == null || s.getCity().isBlank()) {
            throw new InvalidCityException("(empty)");
        }
        log.info("Validating city: {}", s.getCity());
        GeoResult geo = geoValidationService.validateAndExtract(s.getCity());
        s.setRegion(geo.getRegion());
        s.setLat(geo.getLat());
        s.setLon(geo.getLon());
        log.info("City validated — region: {}, lat: {}, lon: {}", geo.getRegion(), geo.getLat(), geo.getLon());

        try {
            Long generatedId = repo.save(s);
            log.info("Student created successfully with id: {}", generatedId);
            s.setId(generatedId);
            List<Course> courses = enrollRepo.findCoursesByStudentId(generatedId);
            reportMailService.sendStudentRegistrationEmail(s, courses);
            return new ApiResponse(
                    Map.of("studentId", generatedId),
                    messageSource.getMessage(
                            "student.created", null, Locale.getDefault()), 201);
        } catch (DuplicateKeyException e) {
            log.error("Student already exists with email: {}", s.getEmail());
            throw new DuplicateKeyException(
                    messageSource.getMessage("student.already.exists", new Object[]{s.getEmail()}, Locale.getDefault()));
        }
    }

    public String update(Long id, Student s) {
        log.info("Updating student with id: {}", id);
        getById(id); // throws if not found
        repo.update(id, s);
        log.info("Student updated successfully with id: {}", id);
        return messageSource.getMessage("student.updated", null, Locale.getDefault());
    }

    public String delete(Long id) {
        log.info("Deleting student with id: {}", id);
        getById(id); // throws if not found
        repo.deleteById(id);
        log.info("Student deleted successfully with id: {}", id);
        return messageSource.getMessage("student.deleted", null, Locale.getDefault());
    }


    public StudentDto getStudentWithCourses(Long id) {
        Student student = getById(id);
        List<Course> courses = enrollRepo.findCoursesByStudentId(id);
        return new StudentDto(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getMobileNumber(),
                student.getParentMobileNumber(),
                student.getCity(),
                student.getRegion(),
                student.getLat(),
                student.getLon(),
                courses
        );
    }
}