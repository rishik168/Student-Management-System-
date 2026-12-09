package com.example.sms.controller;

import com.example.sms.model.Course;
import com.example.sms.repository.CourseRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseController {
    private final CourseRepository courseRepository;
    public CourseController(CourseRepository courseRepository) { this.courseRepository = courseRepository; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseRepository.findAll());
        return "courses/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("pageTitle", "Add Course");
        return "courses/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found")));
        model.addAttribute("pageTitle", "Edit Course");
        return "courses/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Course course, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", course.getId() == null ? "Add Course" : "Edit Course");
            return "courses/form";
        }
        if (courseRepository.findAll().stream().anyMatch(c -> c.getName().equalsIgnoreCase(course.getName())
                && !c.getId().equals(course.getId()))) {
            model.addAttribute("pageTitle", course.getId() == null ? "Add Course" : "Edit Course");
            model.addAttribute("formError", "A course with this name already exists.");
            return "courses/form";
        }
        courseRepository.save(course);
        redirect.addFlashAttribute("success", "Course saved successfully.");
        return "redirect:/courses";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        // Prevent deletion when students are enrolled in the course.
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        if (courseRepository.existsById(id)) {
            // Student references are protected by the database foreign key.
            try {
                courseRepository.delete(course);
                courseRepository.flush();
                redirect.addFlashAttribute("success", "Course deleted successfully.");
            } catch (Exception ex) {
                redirect.addFlashAttribute("error", "Cannot delete a course assigned to students. Reassign them first.");
            }
        }
        return "redirect:/courses";
    }
}
