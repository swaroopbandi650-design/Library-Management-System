package com.library.api.repository;

import com.library.api.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Integer> {

    Optional<Member> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /** Search by name, email, or phone (case-insensitive). */
    @Query("SELECT m FROM Member m WHERE " +
           "LOWER(m.name)  LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "LOWER(m.email) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "m.phone LIKE CONCAT('%',:kw,'%') ORDER BY m.id")
    List<Member> search(@Param("kw") String keyword);
}
