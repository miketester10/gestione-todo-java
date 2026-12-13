package com.example.dataware.todolist.encryption;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "security.encryption")
public class EncryptionProperties {

    @NotBlank
    private String key;

    @NotBlank
    private String salt;
}
