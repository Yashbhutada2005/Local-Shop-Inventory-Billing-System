package com.example.shop.controller;
import com.example.shop.model.Employee;
import com.example.shop.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin/employees")
public class EmployeeController {
 private final EmployeeRepository employees;private final PasswordEncoder encoder;private final String admin;
 public EmployeeController(EmployeeRepository e,PasswordEncoder p,@Value("${shop.admin.username}") String a){employees=e;encoder=p;admin=a;}
 @GetMapping public String list(Model m){m.addAttribute("employees",employees.findAll());return "employees";}
 @PostMapping public String add(@RequestParam String username,@RequestParam String password,RedirectAttributes r){
  String name=username.trim().toLowerCase(java.util.Locale.ROOT);
  if(!name.matches("[a-z0-9._-]{3,40}")||name.equalsIgnoreCase(admin)||employees.findByUsernameIgnoreCase(name).isPresent()||password.length()<8||password.length()>72){r.addFlashAttribute("error","Use an unused username (3–40 letters/numbers/._-) and an 8–72 character password.");}
  else{Employee e=new Employee();e.setUsername(name);e.setPasswordHash(encoder.encode(password));e.setRole("CASHIER");e.setActive(true);employees.save(e);r.addFlashAttribute("success","Cashier account created.");}return "redirect:/admin/employees";
 }
 @PostMapping("/{id}/toggle") public String toggle(@PathVariable long id){Employee e=employees.findById(id).orElseThrow();e.setActive(!e.getActive());employees.save(e);return "redirect:/admin/employees";}
}
