package com.example.ss20_bt1.repository;

import com.example.ss20_bt1.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Integer> {
    @Query("""
            select t from Token t inner join Employee e on t.employee.id = e.id
            where e.id = :employeeId and (t.expired = false or t.revoked = false)
            """)
    List<Token> findAllValidTokensByEmployee(Integer employeeId);

    Optional<Token> findByTokenValue(String tokenValue);
}
