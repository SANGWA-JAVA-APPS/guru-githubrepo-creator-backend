package com.codeguru.github.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.Status;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.codeguru.github.config.GithubConfig;
import com.codeguru.github.web.GithubAutomationException;

@Service
public class GitService {

    public enum ProjectTemplate {
        FRONTEND,
        BACKEND
    }

    private final GithubConfig config;

    public GitService(GithubConfig config) {
        this.config = config;
    }

        public void cloneCommitPush(
            String repoUrl,
            String localFolder,
            ProjectTemplate template,
            String deployAppName,
            Integer frontendPort,
            String backendDeployAppName,
            Integer backendPort
        ) {
        Path localPath = Path.of(localFolder).toAbsolutePath().normalize();

        try {
            Files.createDirectories(localPath.getParent() != null ? localPath.getParent() : localPath);
            if (Files.exists(localPath) && localPath.toFile().listFiles() != null && localPath.toFile().listFiles().length > 0) {
                throw new GithubAutomationException("Local folder already exists and is not empty: " + localPath);
            }

            try (Git git = Git.cloneRepository()
                    .setURI(repoUrl)
                    .setDirectory(new File(localPath.toString()))
                    .setCredentialsProvider(new UsernamePasswordCredentialsProvider(config.getUsername(), config.getToken()))
                    .call()) {

                createTemplateFiles(localPath, template, deployAppName, frontendPort, backendDeployAppName, backendPort);

                git.add().addFilepattern(".").call();

                Status status = git.status().call();
                if (status.isClean()) {
                    return;
                }

                git.commit().setMessage("Initial commit").call();

                git.push()
                        .setCredentialsProvider(new UsernamePasswordCredentialsProvider(config.getUsername(), config.getToken()))
                        .setPushAll()
                        .call();
            }
        } catch (GithubAutomationException ex) {
            throw ex;
        } catch (IOException | GitAPIException ex) {
            throw new GithubAutomationException("Failed to clone/commit/push repository content", ex);
        }
    }

    private void createTemplateFiles(
            Path localPath,
            ProjectTemplate template,
            String deployAppName,
            Integer frontendPort,
            String backendDeployAppName,
            Integer backendPort
    ) throws IOException {
        Files.writeString(localPath.resolve("README.md"), "# Repository created automatically\n");

        if (template == ProjectTemplate.FRONTEND) {
            createFrontendWorkflow(localPath, deployAppName, frontendPort);
        }

        if (template == ProjectTemplate.BACKEND) {
            createBackendWorkflow(localPath, backendDeployAppName, backendPort);
        }
    }

    private void createFrontendWorkflow(Path localPath, String deployAppName, Integer frontendPort) throws IOException {
        if (!StringUtils.hasText(deployAppName)) {
            throw new GithubAutomationException("deployAppName is required for frontend repository creation");
        }

        if (frontendPort == null) {
            throw new GithubAutomationException("frontendPort is required for frontend repository creation");
        }

        Path workflowDir = localPath.resolve(".github").resolve("workflows");
        Files.createDirectories(workflowDir);

        String workflowContent = """
                name: IGIHE CY UBUNTU REACT APP CI/CD - Frontend

                on:
                  push:
                    branches:
                      - main

                jobs:
                  deploy:
                    runs-on: self-hosted

                    steps:
                      - uses: actions/checkout@v4

                      - run: |
                          echo \"HOSTNAME:\"
                          hostname
                          echo \"WHOAMI:\"
                          whoami
                          mkdir -p     /home/administrator/apps_backup/%s
                          rm -r        /home/administrator/apps_backup/%s/* 2>/dev/null || true
                          cp -rf dist/ /home/administrator/apps_backup/%s/
                          /bin/bash    /home/administrator/autoDeploy.sh frontend %s
                          /bin/bash    /home/administrator/autodeployments/subdomain.sh %s %d
                """.formatted(deployAppName, deployAppName, deployAppName, deployAppName, deployAppName, frontendPort);

        Files.writeString(workflowDir.resolve("frontend-cicd.yml"), workflowContent);
    }

    private void createBackendWorkflow(Path localPath, String backendDeployAppName, Integer backendPort) throws IOException {
        if (!StringUtils.hasText(backendDeployAppName)) {
            throw new GithubAutomationException("backendDeployAppName is required for backend repository creation");
        }

        if (backendPort == null) {
            throw new GithubAutomationException("backendPort is required for backend repository creation");
        }

        Path workflowDir = localPath.resolve(".github").resolve("workflows");
        Files.createDirectories(workflowDir);

        String workflowContent = """
                                name: IGIHE CY UBUNTU APP CI/CD - Backend

                                on:
                                    push:
                                        branches:
                                            - main

                                jobs:
                                    deploy:
                                        runs-on: self-hosted

                                        steps:
                                            - name: Checkout repository
                                                uses: actions/checkout@v4

                                            - name: Create folder in apps_backup
                                                run: mkdir -p /home/administrator/apps_backup/%s

                                            - name: Copy repository files to server
                                                run: cp -rf * /home/administrator/apps_backup/%s
                                                # Step 4 - Deploy (only if your runner and target are different)
                                            - name: Run deploy script
                                                run: |
                                                    /bin/bash   /home/administrator/autoDeploy.sh backend %s %d
                                                    /bin/bash    /home/administrator/autodeployments/subdomain.sh %s %d
                                """.formatted(backendDeployAppName, backendDeployAppName, backendDeployAppName, backendPort, backendDeployAppName, backendPort);

        Files.writeString(workflowDir.resolve("backend-cicd.yml"), workflowContent);
    }
}
