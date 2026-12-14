package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.PostForm;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

@Service
public class PostService {
    @Autowired private PostRepository postRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private FileStore fileStore;

    public List<Post> findAll() {
        return postRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Post write(PostForm form, String username) {
        validate(form);
        Member author = memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        Post post = new Post();
        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());
        post.setAuthor(author);
        post.setCreatedAt(LocalDateTime.now());
        post.setCapacity(form.getCapacity());
        post.setPosterFile(fileStore.save(form.getPoster()));
        return postRepository.save(post);
    }

    private void validate(PostForm form) {
        if (form.getCapacity() != null && (form.getCapacity() < 1 || form.getCapacity() > 100))
            throw new IllegalArgumentException("모집 인원은 1~100명으로 입력하세요.");
        if (form.getTitle() == null || form.getTitle().isBlank()
                || form.getContent() == null || form.getContent().isBlank())
            throw new IllegalArgumentException("제목과 내용을 모두 입력하세요.");
        if (form.getTitle().trim().length() > 100)
            throw new IllegalArgumentException("제목은 100자까지 입력할 수 있습니다.");
    }

    public static final int PAGE_SIZE = 10;

    public Page<Post> findPage(String keyword, String type, int page) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE,
            Sort.by(Sort.Direction.DESC, "id"));
        if (keyword == null || keyword.isBlank()) return postRepository.findAll(pageable);
        String term = keyword.trim();
        if ("writer".equals(type)) return postRepository.searchByWriter(term, pageable);
        return postRepository.search(term, pageable);
    }

    public Page<Post> findMine(String username, int page) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE,
            Sort.by(Sort.Direction.DESC, "id"));
        return postRepository.findByAuthor_Username(username, pageable);
    }

    public List<Post> findAllById(Collection<Long> ids) {
        return postRepository.findAllById(ids);
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글이 존재하지 않습니다."));
    }

    @Transactional
    public Post read(Long id) {
        Post post = findById(id);
        post.setViewCount(post.getViewCount() + 1);
        return post;
    }

    public Post findForEdit(Long id) {
        Post post = findById(id);
        checkWriter(post);
        return post;
    }

    public Post edit(Long id, PostForm form) {
        Post post = findForEdit(id);
        validate(form);
        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());
        post.setUpdatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Transactional
    public void delete(Long id) {
        Post post = findById(id);
        if (!isAdmin()) checkWriter(post);
        if (post.getAppliedCount() > 0 || hasEnrollments(post)) {
            throw new IllegalArgumentException("신청자가 있는 모집글은 삭제할 수 없습니다.");
        }
        String posterFile = post.getPosterFile();
        postRepository.delete(post);
        fileStore.delete(posterFile);
    }

    @Autowired private com.example.demo.model.repository.EnrollmentRepository enrollmentRepository;
    private boolean hasEnrollments(Post post) {
        return enrollmentRepository.existsByPost(post);
    }

    private void checkWriter(Post post) {
        String loginUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!post.getAuthor().getUsername().equals(loginUsername))
            throw new AccessDeniedException("본인이 쓴 글만 수정·삭제할 수 있습니다.");
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
