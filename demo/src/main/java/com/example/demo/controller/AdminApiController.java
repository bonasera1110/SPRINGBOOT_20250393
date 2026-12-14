package com.example.demo.controller;

import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.dto.MemberResponse;
import com.example.demo.model.dto.RoleRequest;
import com.example.demo.model.service.MemberService;

@RestController
@RequestMapping("/api/admin/members")
public class AdminApiController {
    @Autowired private MemberService memberService;

    @GetMapping
    public List<MemberResponse> list(@RequestParam(required = false) String keyword) {
        List<Member> members = memberService.searchMembers(keyword);
        return members.stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> get(@PathVariable Long id) {
        return memberService.findById(id)
            .map(member -> ResponseEntity.ok(MemberResponse.from(member)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody MemberForm form) {
        Member saved = memberService.signup(form);
        return ResponseEntity.created(URI.create("/api/admin/members/" + saved.getId()))
            .body(MemberResponse.from(saved));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<MemberResponse> changeRole(@PathVariable Long id,
                                                       @RequestBody RoleRequest request) {
        return ResponseEntity.ok(MemberResponse.from(memberService.changeRole(id, request.role())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        memberService.deleteMemberIfExists(id);
        return ResponseEntity.noContent().build();
    }
}
