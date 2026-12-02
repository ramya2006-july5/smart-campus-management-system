package smartcampus.model;

/**
 * Peer skill sharing record.
 */
public class Skill {
    public enum Category {
        TECHNICAL, NON_TECHNICAL
    }

    private int skillId;
    private String skillName;
    private Category category;
    private String description;
    private String studentName;
    private String contactDetails;
    private Integer postedByUserId;

    public Skill() {
        this.category = Category.TECHNICAL;
    }

    public Skill(int skillId, String skillName, Category category, String description,
                 String studentName, String contactDetails, Integer postedByUserId) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
        this.description = description;
        this.studentName = studentName;
        this.contactDetails = contactDetails;
        this.postedByUserId = postedByUserId;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }

    public Integer getPostedByUserId() {
        return postedByUserId;
    }

    public void setPostedByUserId(Integer postedByUserId) {
        this.postedByUserId = postedByUserId;
    }
}
