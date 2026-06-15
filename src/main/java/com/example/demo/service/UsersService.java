package com.example.demo.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepository;

@Service
public class UsersService {
    
    @Autowired
    UserRepository repo;
    
    @Autowired
    JWTService jwtService;
    
    public Object signupService(Users u1) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Object id = repo.checkEmail(u1.getEmail());
            if (id != null) {
                response.put("code", 501);
                response.put("message", "User already exists");
            } else {
                u1.setRole(1);
                u1.setStatus(1);
                repo.save(u1);
                response.put("code", 200);
                response.put("message", "User Registered Successfully");
            }
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object signinService(Map<String, String> u1) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Users user = repo.findByFullname(u1.get("username"));
            if (user == null) {
                response.put("code", 501);
                response.put("message", "Authentication Failed");
                return response;
            }
            
            Object role = repo.checkCredentials(u1.get("username"), u1.get("password"));
            
            if (role == null) {
                response.put("code", 501);
                response.put("message", "Authentication Failed");
            } else {
                u1.put("id", String.valueOf(user.getId()));
                response.put("code", 200);
                response.put("jwt", jwtService.generateJwt(u1, role.toString()));
                response.put("role", role);
            }
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object uinfo(String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> parsedJWT = jwtService.validateJWT(token);
            Users user = repo.findByFullname(parsedJWT.get("username"));
            
            response.put("code", 200);
            response.put("fullname", user.getFullname());
            response.put("role", user.getRole());
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object getProfile(String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> parsedJWT = jwtService.validateJWT(token);
            Users user = repo.findByFullname(parsedJWT.get("username"));
            
            response.put("code", 200);
            response.put("data", user);
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object getAllUsers(int page, int limit, String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            jwtService.validateJWT(token);
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<Users> users = repo.findAll(pageable);
            
            response.put("code", 200);
            response.put("page", page);
            response.put("size", limit);
            response.put("totalpages", users.getTotalPages());
            response.put("users", users.getContent());
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object getUserById(int id, String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            jwtService.validateJWT(token);
            Users user = repo.findById(id).orElse(null);
            
            if (user == null) {
                response.put("code", 404);
                response.put("message", "User Not Found");
                return response;
            }
            
            response.put("code", 200);
            response.put("user", user);
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object saveUser(Users u1, String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> jwt = jwtService.validateJWT(token);
            Users admin = repo.findByFullname(jwt.get("username"));
            
            if (admin.getRole() < 2) {
                response.put("code", 403);
                response.put("message", "Admin access required");
                return response;
            }
            
            repo.save(u1);
            response.put("code", 200);
            response.put("message", "User saved successfully");
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object updateUser(int id, Users u1, String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> jwt = jwtService.validateJWT(token);
            Users admin = repo.findByFullname(jwt.get("username"));
            
            if (admin.getRole() < 2) {
                response.put("code", 403);
                response.put("message", "Admin access required");
                return response;
            }
            
            Users user = repo.findById(id).orElse(null);
            if (user == null) {
                response.put("code", 404);
                response.put("message", "User not found");
                return response;
            }
            
            if (u1.getFullname() != null) user.setFullname(u1.getFullname());
            if (u1.getPassword() != null) user.setPassword(u1.getPassword());
            if (u1.getPhone() != null) user.setPhone(u1.getPhone());
            if (u1.getEmail() != null) user.setEmail(u1.getEmail());
            if (u1.getRole() != 0) user.setRole(u1.getRole());
            
            repo.save(user);
            response.put("code", 200);
            response.put("message", "User updated successfully");
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
    
    public Object deleteUser(int id, String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> jwt = jwtService.validateJWT(token);
            Users admin = repo.findByFullname(jwt.get("username"));
            
            if (admin.getRole() < 2) {
                response.put("code", 403);
                response.put("message", "Admin access required");
                return response;
            }
            
            Users user = repo.findById(id).orElse(null);
            if (user == null) {
                response.put("code", 404);
                response.put("message", "User not found");
                return response;
            }
            
            repo.deleteById(id);
            response.put("code", 200);
            response.put("message", "User deleted successfully");
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
}