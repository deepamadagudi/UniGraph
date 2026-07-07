package com.unigraph.mapper;

import com.unigraph.model.Student;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class StudentRowMapper implements RowMapper<Student> {

    @Override
    public Student mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Student student = new Student();
        student.setId(rs.getLong("id"));
        student.setName(rs.getString("name"));
        student.setEmail(rs.getString("email"));
        student.setMobileNumber(rs.getString("mobile_number"));
        student.setParentMobileNumber(rs.getString("parent_mobile_number"));
        student.setCity(rs.getString("city"));        // ← add
        student.setRegion(rs.getString("region"));    // ← add
        student.setLat(rs.getDouble("lat"));          // ← add
        student.setLon(rs.getDouble("lon"));
        return student;
    }
}