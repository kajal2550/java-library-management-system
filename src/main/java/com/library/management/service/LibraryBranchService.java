package com.library.management.service;

import com.library.management.model.LibraryBranch;
import com.library.management.repository.LibraryBranchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LibraryBranchService {

    private final LibraryBranchRepository branchRepository;

    @Autowired
    public LibraryBranchService(LibraryBranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public List<LibraryBranch> getAllBranches() {
        return branchRepository.findAll();
    }

    public Optional<LibraryBranch> getBranchById(Long id) {
        return branchRepository.findById(id);
    }

    public LibraryBranch saveBranch(LibraryBranch branch) {
        return branchRepository.save(branch);
    }
}
