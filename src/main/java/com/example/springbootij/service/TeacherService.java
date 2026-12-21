package com.example.springbootij.service;

import com.example.springbootij.entity.Teacher;
import com.example.springbootij.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeacherService {
    private final TeacherRepository teacherRepository;
    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public Optional<Teacher> findById(Long id) {return teacherRepository.findById(id);}
    public List<Teacher> findAll() {return teacherRepository.findAll();}
    public Optional<Teacher> findByUserId(Long userId) {return teacherRepository.findByUser_Id(userId);}
    public boolean existsByUserId(Long id) {return teacherRepository.existsByUser_Id(id);}
    public List<Teacher> findByDepartmentId(Long departmentId) {return teacherRepository.findByDepartments_Id(departmentId);}
    public boolean existsByDepartments(Long departmentId){return teacherRepository.existsByDepartments_Id(departmentId);}

    @Transactional
    public boolean removeDepartmentFromTeacher(Long teacherId, Long departmentId) {
        if (teacherId == null || departmentId == null) {
            throw new IllegalArgumentException(
                    "teacherId and departmentId are required");
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Teacher not found: " + teacherId));

        return teacher.getDepartments()
                .removeIf(department -> departmentId.equals(department.getId()));
    }
}

//public interface TeacherRepository extends JpaRepository<Teacher, Long> {
//    Optional<Teacher> findByUser_Id(Long userId);
//    List<Teacher> findByDepartments_Id(Long departmentId);
//    boolean existsByUser_Id(Long userId);
//    boolean existsByDepartments_Id(Long departmentId);
//}