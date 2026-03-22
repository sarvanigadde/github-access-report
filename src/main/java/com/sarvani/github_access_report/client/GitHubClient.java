package com.sarvani.github_access_report.client;

import com.sarvani.github_access_report.model.github.Repo;
import com.sarvani.github_access_report.model.github.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class GitHubClient {

    @Value("${github.token}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("User-Agent", "github-access-report-app");
        return headers;
    }

    public List<Repo> getRepositories(String org) {
        List<Repo> allRepos = new ArrayList<>();
        int page = 1;

        try {
            while (true) {
                String url = "https://api.github.com/orgs/" + org +
                        "/repos?page=" + page + "&per_page=100";

                ResponseEntity<Repo[]> response =
                        restTemplate.exchange(url, HttpMethod.GET,
                                new HttpEntity<>(getHeaders()), Repo[].class);

                Repo[] repos = response.getBody();

                if (repos == null || repos.length == 0) break;

                allRepos.addAll(Arrays.asList(repos));
                page++;

                Thread.sleep(100);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error fetching repos: " + e.getMessage());
        }

        return allRepos;
    }

    public List<User> getContributors(String org, String repo) {
        try {
            String url = "https://api.github.com/repos/" + org + "/" + repo + "/contributors";

            ResponseEntity<User[]> response =
                    restTemplate.exchange(url, HttpMethod.GET,
                            new HttpEntity<>(getHeaders()), User[].class);

            Thread.sleep(50);

            return response.getBody() != null
                    ? Arrays.asList(response.getBody())
                    : new ArrayList<>();

        } catch (Exception e) {
            System.out.println("Skipping repo: " + repo);
            return new ArrayList<>();
        }
    }

    public List<User> getCollaborators(String org, String repo) {
        try {
            String url = "https://api.github.com/repos/" + org + "/" + repo + "/collaborators";

            ResponseEntity<User[]> response =
                    restTemplate.exchange(url, HttpMethod.GET,
                            new HttpEntity<>(getHeaders()), User[].class);

            Thread.sleep(50);

            return response.getBody() != null
                    ? Arrays.asList(response.getBody())
                    : new ArrayList<>();

        } catch (Exception e) {
            throw new RuntimeException("Cannot fetch collaborators for repo: " + repo);
        }
    }

    public List<User> getUsers(String org, String repo) {
        try {
            return getCollaborators(org, repo); // primary (gives roles)
        } catch (Exception e) {
            System.out.println("Falling back to contributors for repo: " + repo);
            return getContributors(org, repo); // fallback
        }
    }
    
}