package com.example.springbootij.service;

import com.example.springbootij.entity.Student;
import com.example.springbootij.entity.UserGroup;
import com.example.springbootij.repository.StudentRepository;
import com.example.springbootij.repository.UserGroupRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final UserGroupRepository userGroupRepository;
    public StudentService(StudentRepository studentRepository, UserGroupRepository userGroupRepository ) {
        this.studentRepository = studentRepository;
        this.userGroupRepository = userGroupRepository;
    }

    public Optional<Student> getStudentById(Long id){return studentRepository.findById(id);}
    public Optional<Student> getStudentByUserId(Long userId) {return studentRepository.findByUser_Id(userId);}
    public List<Student> getStudentByClassGroupId(Long classGroupId) {return studentRepository.findByClassGroup_Id(classGroupId);}
    public List<Student> getStudentByClassGroup(UserGroup userGroup) {return studentRepository.findByClassGroup_Id(userGroup.getId());}

    @Transactional
    public Student moveStudentToClassGroup(Long studentId, Long classGroupId) {
        if (studentId == null || classGroupId == null) {
            throw new IllegalArgumentException(
                    "studentId and classGroupId are required");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Student not found: " + studentId));

        UserGroup classGroup = userGroupRepository.findById(classGroupId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Class group not found: " + classGroupId));

        if (classGroup.getGroupType() != UserGroup.GroupType.CLASS) {
            throw new IllegalArgumentException(
                    "User group is not a class group: " + classGroupId);
        }

        student.setClassGroup(classGroup);

        return studentRepository.save(student);
    }
    // same question - how do i make a new student or other tings tht you think should be included in this sense


//    public interface StudentRepository extends JpaRepository<Student, Long> {
//        Optional<Student> findByUser_Id(Long userId);
//        List<Student> findByClassGroup_Id(Long classGroupId);
//        List<Student> findByClassGroup(UserGroup classGroup);
//    }


}
