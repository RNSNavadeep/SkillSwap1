package com.skillswap.dto;

import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;

import java.util.List;

public class MatchResultDTO {

    private User user;
    private List<UserSkill> teachSkills;
    private List<UserSkill> learnSkills;
    private int matchScore;
    private String matchTypeLabel;
    private boolean mutualMatch;
    private boolean oneWayMatch;
    private String explanation;
    private List<String> youCanTeachThem;
    private List<String> theyCanTeachYou;
    private double averageRating;
    private long reviewCount;
    private long completedExchangesCount;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<UserSkill> getTeachSkills() { return teachSkills; }
    public void setTeachSkills(List<UserSkill> teachSkills) { this.teachSkills = teachSkills; }

    public List<UserSkill> getLearnSkills() { return learnSkills; }
    public void setLearnSkills(List<UserSkill> learnSkills) { this.learnSkills = learnSkills; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public String getMatchTypeLabel() { return matchTypeLabel; }
    public void setMatchTypeLabel(String matchTypeLabel) { this.matchTypeLabel = matchTypeLabel; }

    public boolean isMutualMatch() { return mutualMatch; }
    public void setMutualMatch(boolean mutualMatch) { this.mutualMatch = mutualMatch; }

    public boolean isOneWayMatch() { return oneWayMatch; }
    public void setOneWayMatch(boolean oneWayMatch) { this.oneWayMatch = oneWayMatch; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public List<String> getYouCanTeachThem() { return youCanTeachThem; }
    public void setYouCanTeachThem(List<String> youCanTeachThem) { this.youCanTeachThem = youCanTeachThem; }

    public List<String> getTheyCanTeachYou() { return theyCanTeachYou; }
    public void setTheyCanTeachYou(List<String> theyCanTeachYou) { this.theyCanTeachYou = theyCanTeachYou; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public long getReviewCount() { return reviewCount; }
    public void setReviewCount(long reviewCount) { this.reviewCount = reviewCount; }

    public long getCompletedExchangesCount() { return completedExchangesCount; }
    public void setCompletedExchangesCount(long completedExchangesCount) { this.completedExchangesCount = completedExchangesCount; }
}
