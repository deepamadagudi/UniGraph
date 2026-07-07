package com.unigraph.mapper;

import com.unigraph.model.EnrollmentDetail;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class EnrollmentDetailRowMapper implements RowMapper<EnrollmentDetail> {

    @Override
    public EnrollmentDetail mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        EnrollmentDetail detail = new EnrollmentDetail();
        detail.setStudentId(rs.getLong("student_id"));
        detail.setStudentName(rs.getString("student_name"));
        detail.setCourseId(rs.getLong("course_id"));
        detail.setCourseName(rs.getString("course_name"));
        return detail;
    }
}