package com.unigraph.repository.repository;

import com.unigraph.model.Department;

import java.util.List;

public interface DepartmentRepository {

    List<Department> findAll();

    Department findById(Long id);

    Long save(Department d);

    int update(Long id, Department d);

    int deleteById(Long id);
}