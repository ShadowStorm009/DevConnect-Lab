package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BusinessRuleViolationException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new BusinessRuleViolationException("DUPLICATE_DEVELOPER");
        }
        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName());
        newDeveloper.setEmail(request.getEmail());
        newDeveloper.setPhoneNumber(request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setLinkedInURL(request.getLinkedInUrl());
        newDeveloper.setGitHubURL(request.getGithubUrl());
        newDeveloper.setYearsOfExperience(request.getYearsOfExperience());
        newDeveloper.setSkills(resolveSkills(request.getSkills()));
        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        validateUniqueFields(developer, request.getEmail(), request.getPhoneNumber());
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) {
            validateUniqueFields(developer, request.getEmail(), developer.getPhoneNumber());
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            validateUniqueFields(developer, developer.getEmail(), request.getPhoneNumber());
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private void validateUniqueFields(Developer developer, String email, String phoneNumber) {
        developerRepository.findByEmail(email).ifPresent(found -> {
            if (!found.getDeveloperId().equals(developer.getDeveloperId())) {
                throw new BusinessRuleViolationException("DUPLICATE_DEVELOPER_EMAIL");
            }
        });
        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(found -> {
            if (!found.getDeveloperId().equals(developer.getDeveloperId())) {
                throw new BusinessRuleViolationException("DUPLICATE_DEVELOPER_PHONE");
            }
        });
    }

    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) return new ArrayList<>();
        List<Skill> result = new ArrayList<>();
        for (String name : names) {
            if (name == null || name.isBlank()) continue;
            String trimmed = name.trim();
            result.add(skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General"))));
        }
        return result.stream().distinct().toList();
    }
}
