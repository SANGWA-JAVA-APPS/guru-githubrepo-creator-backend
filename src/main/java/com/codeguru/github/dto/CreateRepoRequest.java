package com.codeguru.github.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreateRepoRequest {

    @NotBlank(message = "repositoryName is required")
    private String repositoryName;

    @JsonProperty("private")
    private boolean isPrivate;

    @Pattern(regexp = "^[a-zA-Z0-9_-]{3,80}$", message = "deployAppName must be 3-80 chars and contain only letters, numbers, underscore, or dash")
    private String deployAppName;

    @Min(value = 1, message = "frontendPort must be between 1 and 65535")
    @Max(value = 65535, message = "frontendPort must be between 1 and 65535")
    private Integer frontendPort;

    @Pattern(regexp = "^[a-zA-Z0-9_-]{3,80}$", message = "backendDeployAppName must be 3-80 chars and contain only letters, numbers, underscore, or dash")
    private String backendDeployAppName;

    @Min(value = 1, message = "backendPort must be between 1 and 65535")
    @Max(value = 65535, message = "backendPort must be between 1 and 65535")
    private Integer backendPort;

    public String getRepositoryName() {
        return repositoryName;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    public String getDeployAppName() {
        return deployAppName;
    }

    public void setDeployAppName(String deployAppName) {
        this.deployAppName = deployAppName;
    }

    public Integer getFrontendPort() {
        return frontendPort;
    }

    public void setFrontendPort(Integer frontendPort) {
        this.frontendPort = frontendPort;
    }

    public String getBackendDeployAppName() {
        return backendDeployAppName;
    }

    public void setBackendDeployAppName(String backendDeployAppName) {
        this.backendDeployAppName = backendDeployAppName;
    }

    public Integer getBackendPort() {
        return backendPort;
    }

    public void setBackendPort(Integer backendPort) {
        this.backendPort = backendPort;
    }
}
