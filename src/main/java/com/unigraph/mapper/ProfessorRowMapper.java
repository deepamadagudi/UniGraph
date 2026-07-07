package com.unigraph.mapper;

import com.unigraph.model.Professor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ProfessorRowMapper implements RowMapper<Professor> {

    @Override
    public Professor mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        return new Professor(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getLong("dept_id")
        );
    }
}