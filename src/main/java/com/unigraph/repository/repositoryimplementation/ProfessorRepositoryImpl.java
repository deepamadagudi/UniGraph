package com.unigraph.repository.repositoryimplementation;

import com.unigraph.mapper.ProfessorRowMapper;
import com.unigraph.model.Professor;
import com.unigraph.repository.repository.ProfessorRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class ProfessorRepositoryImpl implements ProfessorRepository {

    private final JdbcTemplate jdbc;
    private final ProfessorRowMapper rowMapper;

    public ProfessorRepositoryImpl(JdbcTemplate jdbc, ProfessorRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }
    @Override
    public List<Professor> findAll() {
        return jdbc.query("SELECT id,name,email,dept_id FROM professors", rowMapper);
    }

    @Override
    public Professor findById(Long id) {

        return jdbc.queryForObject(
                "SELECT id,name,email,dept_id FROM professors WHERE id=?",
                rowMapper,
                id
        );
    }

    @Override
    public Long save(Professor p) {

        String sql = "INSERT INTO professors(name,email,dept_id) VALUES(?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getName());
            ps.setString(2, p.getEmail());
            ps.setLong(3, p.getDeptId());
            return ps;}, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Override
    public int update(Long id, Professor p) {

        return jdbc.update("UPDATE professors " + "SET name=?, email=?, dept_id=? " + "WHERE id=?",
                p.getName(),
                p.getEmail(),
                p.getDeptId(),
                id);
    }

    @Override
    public int deleteById(Long id) {
        return jdbc.update("DELETE FROM professors WHERE id=?", id);
    }

}
