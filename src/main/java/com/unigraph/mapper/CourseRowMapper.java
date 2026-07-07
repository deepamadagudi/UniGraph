package com.unigraph.mapper;

import com.unigraph.model.Course;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class CourseRowMapper implements RowMapper<Course> {

    @Override
    public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Course(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getInt("credits"),
                rs.getInt("capacity"),
                rs.getLong("dept_id"),
                rs.getLong("professor_id"),
                rs.getString("suggested_isbn"),
                rs.getString("cover_url")
        );
    }
}