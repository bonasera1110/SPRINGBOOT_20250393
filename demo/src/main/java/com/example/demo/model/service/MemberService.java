package com.example.demo.model.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.repository.CommentRepository;
import com.example.demo.model.repository.EnrollmentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

@Service
public class MemberService implements UserDetailsService {
    @Autowired private MemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private PostRepository postRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;

    private static final List<String> ROLES = List.of("USER", "MANAGER", "ADMIN");

    public Member signup(MemberForm form) {
        if (form.getUsername() == null || form.getUsername().isBlank()
                || form.getPassword() == null || form.getPassword().isBlank()
                || form.getName() == null || form.getName().isBlank()) {
            throw new IllegalArgumentException("아이디, 비밀번호, 이름은 필수입니다.");
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        if (memberRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        Member member = new Member();
        member.setUsername(form.getUsername().trim());
        member.setPassword(passwordEncoder.encode(form.getPassword()));
        member.setName(form.getName().trim());
        member.setRole("USER");
        return memberRepository.save(member);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Member member = memberRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("회원 없음 : " + username));
        return User.builder().username(member.getUsername())
            .password(member.getPassword()).roles(member.getRole()).build();
    }

    public Member findByUsername(String username) {
        return memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다 : " + username));
    }

    public List<Member> findAll() {
        return memberRepository.findAll(Sort.by("id"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Member changeRole(Long id, String role) {
        if (!ROLES.contains(role)) {
            throw new IllegalArgumentException("허용되지 않는 권한입니다 : " + role);
        }
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (member.getUsername().equals(currentUsername) && !"ADMIN".equals(role)) {
            throw new IllegalArgumentException("관리자 본인의 권한은 USER 또는 MANAGER로 변경할 수 없습니다.");
        }
        member.setRole(role);
        return memberRepository.save(member);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMember(Long id) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (member.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("관리자 본인 계정은 삭제할 수 없습니다.");
        }
        if (postRepository.existsByAuthor(member) || commentRepository.existsByAuthor(member)) {
            throw new IllegalArgumentException("작성한 글이나 댓글이 있는 회원은 삭제할 수 없습니다.");
        }
        if (enrollmentRepository.existsByMember(member)) {
            throw new IllegalArgumentException("신청 내역이 있는 회원은 삭제할 수 없습니다.");
        }
        memberRepository.delete(member);
    }

    public List<Member> searchMembers(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String term = keyword.trim();
        return memberRepository.findByUsernameContainingIgnoreCaseOrNameContainingIgnoreCase(term, term);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMemberIfExists(Long id) {
        if (memberRepository.existsById(id)) deleteMember(id);
    }

    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }
}
