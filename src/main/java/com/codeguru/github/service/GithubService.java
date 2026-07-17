package com.codeguru.github.service;

import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GitHub;
import org.kohsuke.github.GitHubBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.codeguru.github.config.GithubConfig;
import com.codeguru.github.web.GithubAutomationException;

@Service
public class GithubService {

    private final GithubConfig config;

    public GithubService(GithubConfig config) {
        this.config = config;
    }

    public String createRepository(String repositoryName, boolean isPrivate) {
        validateGithubCredentials();

        try {
            GitHub github = new GitHubBuilder()
                    .withOAuthToken(config.getToken(), config.getUsername())
                    .build();

            GHRepository repository = github
                .createRepository(repositoryName)
                    .private_(isPrivate)
                    .create();

            return repository.getHttpTransportUrl();
        } catch (Exception ex) {
            throw new GithubAutomationException("Failed to create repository on GitHub", ex);
        }
    }

    private void validateGithubCredentials() {
        System.out.println("-----------------------The token is: "+ config.getToken());
        System.out.println("---------TOKEN AGAIN-----------");
        System.getenv("GITHUB_TOKEN");
        if (!StringUtils.hasText(config.getUsername())) {
            throw new GithubAutomationException("Missing github.username in configuration");
        }
        if (!StringUtils.hasText(config.getToken())) {
            throw new GithubAutomationException("Missing GITHUB_TOKEN environment variable");
        }
    }
}
