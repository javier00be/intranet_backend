package com.example.intranet_school.domain.ports.out;

import org.springframework.core.io.Resource;

public interface StoragePort {
    String store(String originalFilename, byte[] content);
    Resource load(String filename);
    void delete(String filename);
}
