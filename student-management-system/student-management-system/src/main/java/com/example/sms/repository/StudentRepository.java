package com.example.sms.repository;

import com.example.sms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("""
        SELECT s FROM Student s
        LEFT JOIN s.course c
        WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(s.email) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(s.department) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :term, '%'))
        ORDER BY s.id DESC
        """)
    List<Student> search(@Param("term") String term);

    long countByDepartmentIgnoreCase(String department);
}
