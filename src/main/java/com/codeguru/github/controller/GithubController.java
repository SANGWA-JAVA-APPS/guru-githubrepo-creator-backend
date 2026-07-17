package com.codeguru.github.controller;

import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeguru.github.dto.CreateRepoRequest;
import com.codeguru.github.service.GitService;
import com.codeguru.github.service.GitService.ProjectTemplate;
import com.codeguru.github.service.GithubService;
import com.codeguru.github.service.UserCreatedPortService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/github")
@CrossOrigin(origins = "http://localhost:5173")
public class GithubController {

    private static final String APP_DOMAIN = "codeguru-pro.com";

    private final GithubService githubService;
    private final GitService gitService;
    private final UserCreatedPortService userCreatedPortService;

    public GithubController(
            GithubService githubService,
            GitService gitService,
            UserCreatedPortService userCreatedPortService
    ) {
        this.githubService = githubService;
        this.gitService = gitService;
        this.userCreatedPortService = userCreatedPortService;
    }

    @GetMapping("/ports")
    public ResponseEntity<?> getUserCreatedPorts() {
        try {
            return ResponseEntity.ok(userCreatedPortService.getCreatedPorts());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error occurred while fetching ports"));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> createRepository(@Valid @RequestBody CreateRepoRequest request) {
        String repoUrl = githubService.createRepository(request.getRepositoryName(), request.isPrivate());

        gitService.cloneCommitPush(
            repoUrl,
            "./" + request.getRepositoryName(),
            ProjectTemplate.BACKEND,
            null,
            null,
            request.getBackendDeployAppName(),
            request.getBackendPort()
        );

        userCreatedPortService.registerPort("backend", request.getBackendDeployAppName(), request.getBackendPort());

        String accessUrl = buildAccessUrl(request.getBackendDeployAppName(), request.getRepositoryName());
        return ResponseEntity.ok(Map.of("repositoryUrl", repoUrl, "accessUrl", accessUrl));
    }

    @PostMapping("/create/frontend")
    public ResponseEntity<Map<String, String>> createFrontendRepository(@Valid @RequestBody CreateRepoRequest request) {
        String repoUrl = githubService.createRepository(request.getRepositoryName(), request.isPrivate());

        gitService.cloneCommitPush(
                repoUrl,
                "./" + request.getRepositoryName(),
                ProjectTemplate.FRONTEND,
                request.getDeployAppName(),
                request.getFrontendPort(),
                null,
                null
        );

        userCreatedPortService.registerPort("frontend", request.getDeployAppName(), request.getFrontendPort());

        String accessUrl = buildAccessUrl(request.getDeployAppName(), request.getRepositoryName());
        return ResponseEntity.ok(Map.of("repositoryUrl", repoUrl, "accessUrl", accessUrl));
    }

    @PostMapping("/create/backend")
    public ResponseEntity<Map<String, String>> createBackendRepository(@Valid @RequestBody CreateRepoRequest request) {
        String repoUrl = githubService.createRepository(request.getRepositoryName(), request.isPrivate());

        gitService.cloneCommitPush(
                repoUrl,
                "./" + request.getRepositoryName(),
                ProjectTemplate.BACKEND,
                null,
            null,
                request.getBackendDeployAppName(),
                request.getBackendPort()
        );

        userCreatedPortService.registerPort("backend", request.getBackendDeployAppName(), request.getBackendPort());

        String accessUrl = buildAccessUrl(request.getBackendDeployAppName(), request.getRepositoryName());
        return ResponseEntity.ok(Map.of("repositoryUrl", repoUrl, "accessUrl", accessUrl));
    }

    private String buildAccessUrl(String preferredSubdomain, String fallbackSubdomain) {
        String source = hasText(preferredSubdomain) ? preferredSubdomain : fallbackSubdomain;
        String normalized = normalizeSubdomain(source);
        return "https://" + normalized + "." + APP_DOMAIN;
    }

    private String normalizeSubdomain(String raw) {
        if (!hasText(raw)) {
            return "app";
        }

        String normalized = raw.toLowerCase(Locale.ROOT)
                .replace('_', '-')
                .replaceAll("[^a-z0-9-]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");

        return hasText(normalized) ? normalized : "app";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
