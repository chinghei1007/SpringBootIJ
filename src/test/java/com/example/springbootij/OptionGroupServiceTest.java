package com.example.springbootij;

import com.example.springbootij.entity.OptionGroup;
import com.example.springbootij.entity.QuestionOption;
import com.example.springbootij.repository.OptionGroupRepository;
import com.example.springbootij.repository.QuestionOptionRepository;
import com.example.springbootij.service.OptionGroupService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

@DataJpaTest(showSql = false)
@Import(OptionGroupService.class)
public class OptionGroupServiceTest {

    @Autowired private OptionGroupService optionGroupService;
    @Autowired private OptionGroupRepository optionGroupRepository;
    @Autowired private QuestionOptionRepository questionOptionRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void createOpttionGroupWithTwoOptionsCascadesInsert() {
        List<QuestionOption> options = List.of (
            QuestionOption.builder()
                .optionText("Math")
                .optionValue("M").build(),

            QuestionOption.builder()
                .optionText("Science")
                .optionValue("S")
                .build()
        );

        OptionGroup created = optionGroupService.createOptionGroup("Science subjects", options);
        entityManager.flush();
        entityManager.clear();

        OptionGroup stored = optionGroupRepository.findById(created.getId()).orElseThrow();
        assertThat(stored.getOptions()).hasSize(2);

        assertThat(questionOptionRepository.findByOptionGroup_Id(stored.getId())).hasSize(2);
        assertThat(stored.getOptions()).allSatisfy(
                o -> {
                    assertThat(o.getId()).isNotNull();
                    assertThat(o.getOptionGroup().getId()).isEqualTo(stored.getId());
                });
    }

    @Test
    void addOptionAppendsToExistingGroup() {
        OptionGroup group = optionGroupService.createOptionGroup("G1",List.of(QuestionOption.builder()
                .optionText("A")
                .optionValue("a").build()));
        optionGroupService.addOption(group.getId(), "B", "b");

        entityManager.flush();
        entityManager.clear();
        assertThat(questionOptionRepository.findByOptionGroup_Id(group.getId())).hasSize(2);
    }

    @Test
    void removeOptionDeletesOrphan() {
        OptionGroup group = optionGroupService.createOptionGroup("G1",
        List.of(QuestionOption.builder().optionText("A").optionValue("a").build(),
                QuestionOption.builder().optionText("B").optionValue("b").build()));
        Long optionId = group.getOptions().get(0).getId();

    }
}
