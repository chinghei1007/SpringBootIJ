package com.example.springbootij.service;

import com.example.springbootij.entity.OptionGroup;
import com.example.springbootij.entity.QuestionOption;
import com.example.springbootij.repository.OptionGroupRepository;
import com.example.springbootij.repository.QuestionOptionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

//public interface OptionGroupRepository extends JpaRepository<OptionGroup, Long> {
//    List<OptionGroup> findByName(String name);
//}

@Service
public class OptionGroupService {
    private final OptionGroupRepository optionGroupRepository;
    private final QuestionOptionRepository questionOptionRepository;
    public OptionGroupService(OptionGroupRepository optionGroupRepository, QuestionOptionRepository questionOptionRepository) {
        this.optionGroupRepository = optionGroupRepository;
        this.questionOptionRepository = questionOptionRepository;
    }
    public List<OptionGroup> getOptionGroupsByName(String name) {
        return optionGroupRepository.findByName(name);
    };
    public List<QuestionOption> getOptions(Long optionGroupId) {
        return questionOptionRepository.findByOptionGroup_Id(optionGroupId);
    };


    @Transactional
    public OptionGroup createOptionGroup(String name, List<QuestionOption> newOptions){
        if (name == null || name.isBlank()) {throw new IllegalArgumentException("The name of Option Group cannot be empty or blank");}
        if (newOptions == null || newOptions.isEmpty()) {throw new IllegalArgumentException("The provided option list is empty and cannot proceed");}
        //Build name
        OptionGroup optionGroup = OptionGroup.builder().name(name).build();
        //Build Options
        for (QuestionOption incoming : newOptions) {optionGroup.addOption(incoming);}
        return optionGroupRepository.save(optionGroup);
    };

    @Transactional
    public OptionGroup addOption(Long groupId, String optionText, String optionValue) {
        if (groupId == null || optionText == null || optionText.isBlank() || optionValue == null || optionValue.isBlank()) {
            throw new IllegalArgumentException("One or more value here are invalid: groupId, optionText and optionValue");
        }

        OptionGroup optionGroup = optionGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Option group not found: "+ groupId));

        QuestionOption option = QuestionOption.builder()
                .optionText(optionText).optionValue(optionValue).build();
        optionGroup.addOption(option);
        return optionGroup;
    }

    @Transactional
    public OptionGroup removeOption(Long groupId, Long optionId){
        if (groupId == null || optionId == null) {
            throw new IllegalArgumentException("Either groupId or optionId are invalid");
        }

        OptionGroup optiongroup = optionGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Option group not found: " + groupId));

        QuestionOption questionOption = optiongroup.getOptions().stream()
                .filter(o -> optionId.equals(o.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Option" + optionId + " is not in group " + groupId));

        optiongroup.removeOption(questionOption);
        return optiongroup;
    }

}
