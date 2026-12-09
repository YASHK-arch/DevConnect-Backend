package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared helper for normalizing skill name lists and resolving/persisting Skill entities.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<String> normalizeSkillNames(List<String> rawSkills) {
        if (rawSkills == null || rawSkills.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> uniqueByLower = new LinkedHashMap<>();
        for (String raw : rawSkills) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (!trimmed.isEmpty()) {
                uniqueByLower.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        return new ArrayList<>(uniqueByLower.values());
    }

    public List<Skill> resolveSkills(List<String> rawSkills) {
        List<String> normalizedNames = normalizeSkillNames(rawSkills);
        List<Skill> resolved = new ArrayList<>(normalizedNames.size());
        for (String name : normalizedNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.add(skill);
        }
        return resolved;
    }
}
