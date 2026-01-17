package com.example.Edustat_bot.service;

import com.example.Edustat_bot.entity.Institution;
import com.example.Edustat_bot.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // @Autowired o'rniga konstruktor inyeksiya (Lombok orqali)
public class InstitutionService {

    private final InstitutionRepository institutionRepository;

    public List<Institution> getInstitutionsByCategory(String category) {
        return institutionRepository.findByCategoryOrderByDisplayOrderAsc(category);
    }

    public Institution getInstitutionByPoll(String pollType, String pollId) {
        return institutionRepository.findByPollTypeAndPollId(pollType, pollId);
    }

    // Botda muassasa ID-si kelganda topish uchun kerak
    public Optional<Institution> findById(Long id) {
        return institutionRepository.findById(id);
    }

    public void saveInstitution(Institution institution) {
        institutionRepository.save(institution);
    }

    public void saveAllInstitutions(List<Institution> institutions) {
        institutionRepository.saveAll(institutions);
    }

    public List<Institution> searchByName(String name) {
        return institutionRepository.findByNameContainingIgnoreCase(name);
    }

}