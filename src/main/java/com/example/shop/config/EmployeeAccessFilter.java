package com.example.shop.config;
import com.example.shop.repository.EmployeeRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class EmployeeAccessFilter extends OncePerRequestFilter {
 private final EmployeeRepository employees;
 public EmployeeAccessFilter(EmployeeRepository e){employees=e;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth!=null&&auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_CASHIER"))){
   boolean active=employees.findByUsernameIgnoreCase(auth.getName()).map(e->e.getActive()).orElse(false);
   if(!active){if(req.getSession(false)!=null)req.getSession(false).invalidate();SecurityContextHolder.clearContext();res.sendRedirect("/login?disabled");return;}
  }chain.doFilter(req,res);
 }
}
