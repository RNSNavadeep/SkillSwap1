package com.skillswap.dto;

public class SkillStatDTO {

    private final String skillName;
    private final long count;
    private final int barPercent;

    public SkillStatDTO(String skillName, long count, int barPercent) {
        this.skillName = skillName;
        this.count = count;
        this.barPercent = barPercent;
    }

    public String getSkillName() { return skillName; }
    public long getCount() { return count; }
    public int getBarPercent() { return barPercent; }
}
