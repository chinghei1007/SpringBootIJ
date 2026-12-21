package com.example.springbootij;

import com.example.springbootij.entity.Department;
import com.example.springbootij.repository.DepartmentRepository;
import com.example.springbootij.service.DepartmentService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
@Import(DepartmentService.class)
public class DepartmentServiceTest {
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void createDepartmentSavesIt() {
        Department created = departmentService.createDepart("MATH", "Mathematics");

        entityManager.flush();
        entityManager.clear();

        Department stored = departmentRepository.findById(created.getId()).orElseThrow();

        assertThat(stored.getDepartmentId()).isEqualTo("MATH");
        assertThat(stored.getDepartmentLabel()).isEqualTo("Mathematics");

    }
}
