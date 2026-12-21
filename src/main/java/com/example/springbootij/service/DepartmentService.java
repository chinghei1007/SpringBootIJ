package com.example.springbootij.service;

import com.example.springbootij.entity.Department;
import com.example.springbootij.repository.DepartmentRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//Optional<Department> findByDepartmentId(String departmentId);
//List<Department> findByDepartmentLabel(String departmentLabel);
//List<Department> findByDepartmentLabelContaining(String departmentLabel);
//List<Department> findDistinctByTeachers_Id(Long teacherId);
//boolean existsByDepartmentId(String departmentId);
//boolean existsByDepartmentLabel(String departmentLabel);
//boolean existsByDepartmentLabelContaining(String departmentLabel);

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Optional<Department> getDepartmentById(String departmentId) {return departmentRepository.findByDepartmentId(departmentId);}
    public List<Department> getDepartmentByLabel(String departmentLabel) {return departmentRepository.findByDepartmentLabel(departmentLabel);}
    public List<Department> getAllDepartments() {return departmentRepository.findAll();}
    public List<Department> getDepartmentByLabelIncluding(String departmentLabelSnippet) {return departmentRepository.findByDepartmentLabelContaining(departmentLabelSnippet);}
    public List<Department> getDistinctDepartmentsByTeacherId(Long teacherId) {return departmentRepository.findDistinctByTeachers_Id(teacherId);}
    public boolean existsByDepartmentId(Long departmentId) {return departmentRepository.existsById(departmentId);}
    public boolean existsByDepartmentLabel(String departmentLabel) {return departmentRepository.existsByDepartmentLabel(departmentLabel);}
    public boolean existsDepartmentByLabelContaining(String departmentLabelSnippet) {return departmentRepository.existsByDepartmentLabelContaining(departmentLabelSnippet);}

    @Transactional
    public Department createDepart(String departmentId, String departmentLabel) {
        if (departmentId == null || departmentId.isBlank()){
            throw new IllegalArgumentException("Department id cannot be null or blank");
        }
        if (departmentRepository.existsByDepartmentId(departmentId)) {
            throw new IllegalArgumentException("Department with id " + departmentId + " already exists");
        }

        Department department = Department.builder()
                .departmentId(departmentId)
                .departmentLabel(departmentLabel)
                .build();

        return departmentRepository.save(department);
    }

    @Transactional
    public Department renameDepartment(Long id, String newLabel) {
        if(newLabel == null || newLabel.isBlank()){
            throw new IllegalArgumentException("New label cannot be null or blank");
        }

        Department department = departmentRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Department not found: " + id));
        department.setDepartmentLabel(newLabel);
        return departmentRepository.save(department);
    }
    // currently i am still just seeing that how to call the repository directly, but i am still not sure how to build a new department myself, currerntly i just know that adding trasactional
    // what are some default functions from the repository or provided through JPA so that i don't need to write them myself
    // I am seeing previously having findAll which itself does not require a seperate function
    // also seeing that .save itself might sometimes contribute to making a new record? is that correct.
}
