package com.example.sms.service;

import com.example.sms.model.Course;
import com.example.sms.model.Student;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> findAll() { return studentRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Student> search(String term) {
        return term == null || term.isBlank() ? findAll() : studentRepository.search(term.trim());
    }

    @Transactional(readOnly = true)
    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
    }

    public void save(Student student, Long courseId) {
        if (student.getId() == null) {
            if (studentRepository.existsByEmail(student.getEmail()))
                throw new IllegalArgumentException("A student with this email already exists.");
        } else if (studentRepository.existsByEmailAndIdNot(student.getEmail(), student.getId())) {
            throw new IllegalArgumentException("Another student is already using this email.");
        }
        Course course = null;
        if (courseId != null) {
            course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected course does not exist."));
        }
        student.setCourse(course);
        studentRepository.save(student);
    }

    public void delete(Long id) { studentRepository.delete(findById(id)); }

    @Transactional(readOnly = true)
    public long count() { return studentRepository.count(); }
}
