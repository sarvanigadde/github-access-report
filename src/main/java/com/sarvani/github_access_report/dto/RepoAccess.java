package com.sarvani.github_access_report.dto;

public class RepoAccess {

    private String repoName;
    private String accessType;

    public RepoAccess(String repoName, String accessType) {
        this.repoName = repoName;
        this.accessType = accessType;
    }

    public String getRepoName() {
        return repoName;
    }

    public String getAccessType() {
        return accessType;
    }
}