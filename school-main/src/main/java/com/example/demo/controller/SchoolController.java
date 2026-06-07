package com.example.demo.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;

import com.example.demo.model.Student;
import com.example.demo.model.Principal;
import com.example.demo.model.Teacher;
import com.example.demo.repository.SchoolRepository;

@Controller
public class SchoolController {

    private static final Logger logger = LoggerFactory.getLogger(SchoolController.class);

    private final SchoolRepository schoolRepository;

    public SchoolController(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
    }

    // Root path - redirect to welcome
    @GetMapping("/")
    public String root() {
        return "redirect:/welcome";
    }

    // Display all students (with search support)
    @GetMapping("/students")
    public String home(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Student> students = (search != null && !search.isEmpty()) ? schoolRepository.searchStudents(search) : schoolRepository.getAllStudents();
        model.addAttribute("students", students);
        return "index";
    }

    // Show add student form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "add";
    }

    // Add student and show success message
    @PostMapping("/add")
    public String addStudent(@ModelAttribute Student student, Model model) {
        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            model.addAttribute("errorMessage", "❌ Email is required!");
            model.addAttribute("student", student);
            return "add";
        }

        if (schoolRepository.studentEmailExists(student.getEmail())) {
            model.addAttribute("errorMessage", "❌ A student with email '" + student.getEmail() + "' already exists! Please use a different email.");
            model.addAttribute("student", student);
            logger.warn("⚠️ Duplicate student email attempt: " + student.getEmail());
            return "add";
        }

        if (!schoolRepository.addStudent(student)) {
            model.addAttribute("errorMessage", "❌ Database error occurred. Please try again.");
            model.addAttribute("student", student);
            return "add";
        }

        return "redirect:/principal/dashboard";
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = schoolRepository.getStudentById(id);
        if (student == null) {
            logger.error("❌ Student not found with ID: " + id);
            return "redirect:/";
        }
        model.addAttribute("student", student);
        return "edit";
    }

    // Update student and show success message
    @PostMapping("/update")
    public String updateStudent(@ModelAttribute Student student, Model model) {
        if (!schoolRepository.updateStudent(student)) {
            logger.error("❌ Failed to update student with ID: " + student.getId());
        }
        return "redirect:/principal/dashboard";
    }

    // Delete student and show success message
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id, Model model) {
        if (!schoolRepository.deleteStudent(id)) {
            logger.error("❌ Failed to delete student with ID: " + id);
        }
        return "redirect:/principal/dashboard";
    }

    // Display all principals
    @GetMapping("/principals")
    public String listPrincipals(Model model) {
        List<Principal> principals = schoolRepository.getAllPrincipals();
        model.addAttribute("principals", principals);
        return "principal";
    }

    // Show add principal form
    @GetMapping("/add-principal")
    public String showAddPrincipalForm(Model model) {
        model.addAttribute("principal", new Principal());
        return "add-principal";
    }

    // Add principal
    @PostMapping("/add-principal")
    public String addPrincipal(@ModelAttribute Principal principal, Model model) {
        if (schoolRepository.principalEmailExists(principal.getEmail())) {
            model.addAttribute("errorMessage", "❌ A principal with this email already exists!");
            model.addAttribute("principal", principal);
            return "add-principal";
        }

        if (!schoolRepository.addPrincipal(principal)) {
            model.addAttribute("errorMessage", "❌ Database error occurred during add.");
            model.addAttribute("principal", principal);
            return "add-principal";
        }

        return "redirect:/principal/dashboard";
    }

    // Show edit principal form
    @GetMapping("/edit-principal/{id}")
    public String showEditPrincipalForm(@PathVariable Long id, Model model) {
        Principal principal = schoolRepository.getPrincipalById(id);
        if (principal == null) {
            logger.error("❌ Principal not found with ID: " + id);
            return "redirect:/principals";
        }
        model.addAttribute("principal", principal);
        return "edit-principal";
    }

    // Update principal
    @PostMapping("/update-principal")
    public String updatePrincipal(@ModelAttribute Principal principal, Model model) {
        if (!schoolRepository.updatePrincipal(principal)) {
            logger.error("❌ Failed to update principal with ID: " + principal.getId());
        }
        return "redirect:/principal/dashboard";
    }

    // Delete principal
    @GetMapping("/delete-principal/{id}")
    public String deletePrincipal(@PathVariable Long id, Model model) {
        if (!schoolRepository.deletePrincipal(id)) {
            logger.error("❌ Failed to delete principal with ID: " + id);
        }
        return "redirect:/principal/dashboard";
    }

    // Admin login - show login page
    @GetMapping("/admin/login")
    public String showAdminLogin(Model model) {
        model.addAttribute("loginEmail", "");
        return "admin-login";
    }

    // Admin login - process
    @PostMapping("/admin/login")
    public String processAdminLogin(@RequestParam String email, @RequestParam String password, Model model, HttpSession session) {
        Principal principal = schoolRepository.authenticatePrincipal(email, password);
        if (principal != null) {
            session.setAttribute("principalEmail", principal.getEmail());
            session.setAttribute("userRole", principal.getRole() != null ? principal.getRole() : "admin");
            return "redirect:/principal/dashboard";
        }
        model.addAttribute("errorMessage", "Invalid credentials");
        return "admin-login";
    }

    // Logout - invalidate session and redirect to welcome
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        try {
            session.invalidate();
        } catch (Exception e) {
            logger.warn("Error invalidating session", e);
        }
        return "redirect:/welcome";
    }

    // Welcome page
    @GetMapping("/welcome")
    public String welcomePage() {
        return "welcome";
    }

    // Display all teachers
    @GetMapping("/teachers")
    public String listTeachers(Model model) {
        List<Teacher> teachers = schoolRepository.getAllTeachers();
        model.addAttribute("teachers", teachers);
        return "teacher";
    }

    // Show add teacher form
    @GetMapping("/add-teacher")
    public String showAddTeacherForm(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "add-teacher";
    }

    // Add teacher
    @PostMapping("/add-teacher")
    public String addTeacher(@ModelAttribute Teacher teacher, Model model) {
        if (teacher.getEmail() == null || teacher.getEmail().trim().isEmpty()) {
            model.addAttribute("errorMessage", "❌ Email is required!");
            model.addAttribute("teacher", teacher);
            return "add-teacher";
        }

        if (schoolRepository.teacherEmailExists(teacher.getEmail())) {
            model.addAttribute("errorMessage", "❌ A teacher with email '" + teacher.getEmail() + "' already exists! Please use a different email.");
            model.addAttribute("teacher", teacher);
            logger.warn("⚠️ Duplicate teacher email attempt: " + teacher.getEmail());
            return "add-teacher";
        }

        if (!schoolRepository.addTeacher(teacher)) {
            model.addAttribute("errorMessage", "❌ Database error occurred. Please try again.");
            model.addAttribute("teacher", teacher);
            return "add-teacher";
        }

        return "redirect:/principal/dashboard";
    }

    // Show edit teacher form
    @GetMapping("/edit-teacher/{id}")
    public String showEditTeacherForm(@PathVariable Long id, Model model) {
        Teacher teacher = schoolRepository.getTeacherById(id);
        if (teacher == null) {
            logger.error("❌ Teacher not found with ID: " + id);
            return "redirect:/teachers";
        }
        model.addAttribute("teacher", teacher);
        return "edit-teacher";
    }

    // Update teacher
    @PostMapping("/update-teacher")
    public String updateTeacher(@ModelAttribute Teacher teacher, Model model) {
        if (!schoolRepository.updateTeacher(teacher)) {
            logger.error("❌ Failed to update teacher with ID: " + teacher.getId());
        }
        return "redirect:/principal/dashboard";
    }

    // Delete teacher
    @GetMapping("/delete-teacher/{id}")
    public String deleteTeacher(@PathVariable Long id, Model model) {
        if (!schoolRepository.deleteTeacher(id)) {
            logger.error("❌ Failed to delete teacher with ID: " + id);
        }
        return "redirect:/principal/dashboard";
    }

    // Principal dashboard: view all students and teachers (requires principal login)
    @GetMapping("/principal/dashboard")
    public String principalDashboard(@RequestParam(value = "search", required = false) String search, Model model, HttpSession session) {
        Object role = session.getAttribute("userRole");
        if (role == null || !"admin".equals(role)) {
            return "redirect:/admin/login";
        }
        List<Student> students = (search != null && !search.isEmpty()) ? schoolRepository.searchStudents(search) : schoolRepository.getAllStudents();
        List<Teacher> teachers = (search != null && !search.isEmpty()) ? schoolRepository.searchTeachers(search) : schoolRepository.getAllTeachers();
        model.addAttribute("students", students);
        model.addAttribute("teachers", teachers);
        model.addAttribute("principalEmail", session.getAttribute("principalEmail"));
        model.addAttribute("search", search);
        return "principal-dashboard";
    }
}
