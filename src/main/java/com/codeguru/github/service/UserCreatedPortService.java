package com.codeguru.github.service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserCreatedPortService {

    private final CopyOnWriteArrayList<CreatedPortRecord> createdPorts = new CopyOnWriteArrayList<>();

    public void registerPort(String appType, String appName, Integer port) {
        if (port == null) {
            return;
        }

        String resolvedAppName = StringUtils.hasText(appName) ? appName : "unknown-app";
        String resolvedAppType = StringUtils.hasText(appType) ? appType : "unknown";

        createdPorts.add(0, new CreatedPortRecord(
                resolvedAppType,
                resolvedAppName,
                port,
                Instant.now().toString()
        ));
    }

    public List<CreatedPortRecord> getCreatedPorts() {
        return List.copyOf(createdPorts);
    }

    public record CreatedPortRecord(String appType, String appName, Integer port, String createdAt) {
    }
}
