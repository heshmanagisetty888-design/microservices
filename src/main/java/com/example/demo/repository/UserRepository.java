package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.demo.model.Users;

@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {
    
    
	@Query("select U.role from Users U where LOWER(U.fullname) = LOWER(:fullname) and U.password = :pwd ")
	public Object checkCredentials(@Param("fullname") String fullname, @Param("pwd") String password);
    
    @Query("SELECT U.id FROM Users U WHERE U.email = :email")
    public Object checkEmail(@Param("email") String email);
    
  
    public Users findByFullname(String fullname);
    
    @Query("SELECT U FROM Users U WHERE U.fullname = :fullname")
    public Object getprofile(@Param("fullname") String fullname);
    
    @Query("SELECT CASE WHEN COUNT(U) > 0 THEN true ELSE false END FROM Users U WHERE U.id = :userId AND U.role = 2")
    public boolean isAdmin(@Param("userId") int userId);
    
    @Query("SELECT U.id, U.fullname, U.email, U.phone, U.role FROM Users U WHERE U.id = :userId")
    public Object getUserBasicInfo(@Param("userId") int userId);
}