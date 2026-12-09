package com.example.sms.controller;

import com.example.sms.model.Student;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentController {
    private final StudentService studentService;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public StudentController(StudentService studentService, CourseRepository courseRepository,
                             StudentRepository studentRepository) {
        this.studentService = studentService;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("studentCount", studentService.count());
        model.addAttribute("courseCount", courseRepository.count());
        model.addAttribute("departments", studentRepository.findAll().stream()
                .map(Student::getDepartment).distinct().count());
        return "dashboard";
    }

    @GetMapping("/students")
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("students", studentService.search(q));
        model.addAttribute("q", q == null ? "" : q);
        return "students/list";
    }

    @GetMapping("/students/new")
    public String createForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("pageTitle", "Add Student");
        return "students/form";
    }

    @GetMapping("/students/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("pageTitle", "Edit Student");
        return "students/form";
    }

    @PostMapping("/students/save")
    public String save(@Valid @ModelAttribute Student student, BindingResult result,
                       @RequestParam(required = false) Long courseId, Model model,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("courses", courseRepository.findAll());
            model.addAttribute("pageTitle", student.getId() == null ? "Add Student" : "Edit Student");
            return "students/form";
        }
        try {
            studentService.save(student, courseId);
            redirect.addFlashAttribute("success", "Student saved successfully.");
            return "redirect:/students";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("courses", courseRepository.findAll());
            model.addAttribute("pageTitle", student.getId() == null ? "Add Student" : "Edit Student");
            model.addAttribute("formError", ex.getMessage());
            return "students/form";
        }
    }

    @PostMapping("/students/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        studentService.delete(id);
        redirect.addFlashAttribute("success", "Student deleted successfully.");
        return "redirect:/students";
    }
}
