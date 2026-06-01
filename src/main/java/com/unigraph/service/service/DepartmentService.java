package com.unigraph.service.service;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Department;

import java.util.List;

public interface DepartmentService {

    List<Department> getAll();

    Department getById(Long id);

    ApiResponse create(Department d);

    String update(Long id, Department d);

    String delete(Long id);
}