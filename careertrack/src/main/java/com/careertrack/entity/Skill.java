package com.careertrack.entity;

import javax.persistence.*;

@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(nullable = false)
    private String skillName;

    @Column(nullable = false)
    private String category; // Programming Languages, Web Tech, Databases, Core CS, Soft Skills

    @Column(nullable = false)
    private String proficiency; // Beginner, Intermediate, Advanced, Expert

    private int proficiencyPercent = 50;

    public Skill() {}

    public Skill(User student, String skillName, String category, String proficiency) {
        this.student = student;
        this.skillName = skillName;
        this.category = category;
        setProficiency(proficiency);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getProficiency() { return proficiency; }
    public void setProficiency(String proficiency) {
        this.proficiency = proficiency;
        if ("Beginner".equalsIgnoreCase(proficiency)) this.proficiencyPercent = 25;
        else if ("Intermediate".equalsIgnoreCase(proficiency)) this.proficiencyPercent = 50;
        else if ("Advanced".equalsIgnoreCase(proficiency)) this.proficiencyPercent = 75;
        else if ("Expert".equalsIgnoreCase(proficiency)) this.proficiencyPercent = 100;
    }

    public int getProficiencyPercent() { return proficiencyPercent; }
    public void setProficiencyPercent(int proficiencyPercent) { this.proficiencyPercent = proficiencyPercent; }
}