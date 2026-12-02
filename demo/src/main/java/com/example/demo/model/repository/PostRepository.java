package com.example.demo.model.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;

import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Repository // 게시글 리포지토리 : save, findAll, findById, delete 는 이미 있다
public interface PostRepository extends JpaRepository<Post, Long> {
    // [10주차] 단계 2 : 제목 또는 내용에 검색어가 들어간 글 (JPQL)
@Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
Page<Post> search(@Param("keyword") String keyword, Pageable pageable);
boolean existsByAuthor(Member author); // 이 회원이 쓴 글이 있는지

// [13주차] 단계 3 : 비관적 잠금 = SELECT ... FOR UPDATE (먼저 잡은 트랜잭션이 끝날 때까지 다른 트랜잭션은 기다린다)
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Post p WHERE p.id = :id")
Optional<Post> findByIdForUpdate(@Param("id") Long id);

}
