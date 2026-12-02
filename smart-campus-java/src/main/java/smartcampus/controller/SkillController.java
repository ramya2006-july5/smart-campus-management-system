package smartcampus.controller;

import java.util.List;
import smartcampus.dao.SkillDAO;
import smartcampus.model.Skill;
import smartcampus.util.CampusException;
import smartcampus.util.FileExportUtil;
import smartcampus.util.ValidationUtil;

/**
 * Controller for campus Skill Sharing postings and search.
 */
public class SkillController {
    private final SkillDAO skillDAO = new SkillDAO();

    public List<Skill> getAllSkills() throws CampusException {
        return skillDAO.findAll();
    }

    public List<Skill> searchSkills(String keyword) throws CampusException {
        if (ValidationUtil.isBlank(keyword)) {
            return skillDAO.findAll();
        }
        return skillDAO.search(keyword);
    }

    public void postSkill(Skill skill, String actorUsername) throws CampusException {
        ValidationUtil.requireNonBlank(skill.getSkillName(), "Skill Name");
        ValidationUtil.requireNonBlank(skill.getDescription(), "Description");
        ValidationUtil.requireNonBlank(skill.getStudentName(), "Student Name");
        ValidationUtil.requireNonBlank(skill.getContactDetails(), "Contact Details");
        skillDAO.create(skill);
        FileExportUtil.logActivity(actorUsername, "Posted skill: " + skill.getSkillName());
    }

    public void deleteSkill(int skillId, String actorUsername) throws CampusException {
        skillDAO.delete(skillId);
        FileExportUtil.logActivity(actorUsername, "Removed skill #" + skillId);
    }
}
