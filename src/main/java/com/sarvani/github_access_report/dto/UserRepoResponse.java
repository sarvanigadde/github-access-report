package com.sarvani.github_access_report.dto;

import java.util.List;
import java.util.Map;

public class UserRepoResponse {

    private Map<String, List<RepoAccess>> userToRepos;
    private int totalRepositories;

    public UserRepoResponse(Map<String, List<RepoAccess>> userToRepos, int totalRepositories) {
        this.userToRepos = userToRepos;
        this.totalRepositories = totalRepositories;
    }

    public Map<String, List<RepoAccess>> getUserToRepos() {
        return userToRepos;
    }

    public int getTotalRepositories() {
        return totalRepositories;
    }
}