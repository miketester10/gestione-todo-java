package com.example.dataware.todolist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

import com.example.dataware.todolist.encryption.EncryptionProperties;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class EncryptionConfig {

    private final EncryptionProperties encryptionProperties;

    @Bean
    public TextEncryptor textEncryptor() {
        return Encryptors.text(encryptionProperties.getKey(), encryptionProperties.getSalt());
    }

}
