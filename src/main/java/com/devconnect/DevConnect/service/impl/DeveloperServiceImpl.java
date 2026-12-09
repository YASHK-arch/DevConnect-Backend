package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            DeveloperMapper developerMapper
    ) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        String trimmedSkill = requireNonBlank(skill, "skill");
        return developerRepository.getDeveloperBySkill(trimmedSkill).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");
        String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(request.getBio(), "bio");
        validateYearsOfExperience(request.getYearsOfExperience());

        checkUniqueEmailAndPhone(email, phoneNumber, null);

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(trimOrNull(request.getCity()));
        developer.setGithubInURL(trimOrNull(request.getGithubUrl()));
        developer.setLinkedInURL(trimOrNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        Developer existing = findDeveloperOrThrow(id);

        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");
        String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(request.getBio(), "bio");
        validateYearsOfExperience(request.getYearsOfExperience());

        checkUniqueEmailAndPhone(email, phoneNumber, id);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setCity(trimOrNull(request.getCity()));
        existing.setGithubInURL(trimOrNull(request.getGithubUrl()));
        existing.setLinkedInURL(trimOrNull(request.getLinkedInUrl()));
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(skillResolver.resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        Developer existing = findDeveloperOrThrow(id);

        if (request.isNameProvided()) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.isEmailProvided()) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException("Developer with email '" + email + "' already exists");
            }
            existing.setEmail(email);
        }
        if (request.isPhoneNumberProvided()) {
            String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new DuplicateResourceException("Developer with phoneNumber '" + phoneNumber + "' already exists");
            }
            existing.setPhoneNumber(phoneNumber);
        }
        if (request.isBioProvided()) {
            existing.setBio(requireNonBlank(request.getBio(), "bio"));
        }
        if (request.isCityProvided()) {
            existing.setCity(trimOrNull(request.getCity()));
        }
        if (request.isGithubUrlProvided()) {
            existing.setGithubInURL(trimOrNull(request.getGithubUrl()));
        }
        if (request.isLinkedInUrlProvided()) {
            existing.setLinkedInURL(trimOrNull(request.getLinkedInUrl()));
        }
        if (request.isYearsOfExperienceProvided()) {
            validateYearsOfExperience(request.getYearsOfExperience());
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isSkillsProvided()) {
            existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    private void checkUniqueEmailAndPhone(String email, String phoneNumber, Long excludeId) {
        boolean emailExists = excludeId == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndIdNot(email, excludeId);
        if (emailExists) {
            throw new DuplicateResourceException("Developer with email '" + email + "' already exists");
        }

        boolean phoneExists = excludeId == null
                ? developerRepository.existsByPhoneNumber(phoneNumber)
                : developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, excludeId);
        if (phoneExists) {
            throw new DuplicateResourceException("Developer with phoneNumber '" + phoneNumber + "' already exists");
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException("Field '" + fieldName + "' is required and must not be blank");
        }
        return value.trim();
    }

    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }

    private void validateYearsOfExperience(Double years) {
        if (years != null && (years < 0 || years > 60)) {
            throw new BadRequestException("Field 'yearsOfExperience' must be between 0 and 60");
        }
    }
}
