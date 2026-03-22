package com.sarvani.github_access_report.service;

import com.sarvani.github_access_report.client.GitHubClient;
import com.sarvani.github_access_report.dto.RepoAccess;
import com.sarvani.github_access_report.dto.UserRepoResponse;
import com.sarvani.github_access_report.model.github.Repo;
import com.sarvani.github_access_report.model.github.User;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AccessService {

    private final GitHubClient gitHubClient;

    public AccessService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    public UserRepoResponse generateReport(String org) {

        List<Repo> repos = gitHubClient.getRepositories(org);

        Map<String, List<RepoAccess>> userToRepos = new ConcurrentHashMap<>();

        repos.parallelStream().forEach(repo -> {

            List<User> users = gitHubClient.getUsers(org, repo.getName());

            for (User user : users) {

                String accessType = getAccessType(user);
                RepoAccess access = new RepoAccess(repo.getName(), accessType);

                userToRepos
                        .computeIfAbsent(user.getLogin(), k -> Collections.synchronizedList(new ArrayList<>()))
                        .add(access);
            }
        });

        return new UserRepoResponse(userToRepos, repos.size());
    }

    private String getAccessType(User user) {

        if (user.getPermissions() == null) {
            System.out.println("Permissions not available for user: " + user.getLogin());
            return "READ";
        }

        if (Boolean.TRUE.equals(user.getPermissions().getAdmin())) {
            return "ADMIN";
        } else if (Boolean.TRUE.equals(user.getPermissions().getPush())) {
            return "WRITE";
        } else {
            return "READ";
        }
    }
}