package com.library.management.controller;

import com.library.management.model.Member;
import com.library.management.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    @Autowired
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public String listMembers(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Member> members;
        if (search != null && !search.trim().isEmpty()) {
            members = memberService.searchMembers(search);
        } else {
            members = memberService.getAllMembers();
        }

        model.addAttribute("members", members);
        model.addAttribute("searchQuery", search);
        model.addAttribute("newMember", new Member());
        model.addAttribute("activePage", "members");
        return "members";
    }

    @PostMapping("/save")
    public String saveMember(@Valid @ModelAttribute("newMember") Member member,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("members", memberService.getAllMembers());
            model.addAttribute("activePage", "members");
            model.addAttribute("showAddModal", true);
            return "members";
        }

        memberService.saveMember(member);
        redirectAttributes.addFlashAttribute("successMessage", "Member registered successfully!");
        return "redirect:/members";
    }

    @PostMapping("/delete/{id}")
    public String deleteMember(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            memberService.deleteMember(id);
            redirectAttributes.addFlashAttribute("successMessage", "Member record removed!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete member with active borrowings.");
        }
        return "redirect:/members";
    }
}
