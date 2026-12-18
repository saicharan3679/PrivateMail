
package com.privatemail.privatemail_backend;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class EmailAliasService {

    private final EmailAliasRepository repository;
    private final AddyApiService addyApiService;
    private final ObjectMapper objectMapper;

    public EmailAliasService(
            EmailAliasRepository repository,
            AddyApiService addyApiService,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.addyApiService = addyApiService;
        this.objectMapper = objectMapper;
    }

    public List<EmailAlias> getAllAliases() {
        return repository.findAll();
    }

    public EmailAlias saveAlias(EmailAlias alias) {
        return repository.save(alias);
    }

    // Create a real alias through addy.io
    public EmailAlias createAlias(
            String websiteName,
            String websiteUrl) throws Exception {

        if (websiteName == null || websiteName.isBlank()) {
            throw new IllegalArgumentException(
                    "Website name is required.");
        }

        if (websiteUrl != null && !websiteUrl.isBlank()
                && !websiteUrl.matches("^https?://.+")) {
            throw new IllegalArgumentException(
                    "Website URL must start with http:// or https://.");
        }

        String cleanName = websiteName.trim();
        String cleanUrl = websiteUrl == null || websiteUrl.isBlank()
                ? null : websiteUrl.trim();

        String response = addyApiService.createAlias(cleanName);

        JsonNode data = objectMapper
                .readTree(response)
                .path("data");

        String email = data.path("email").asString(null);
        String aliasId = data.path("id").asString(null);

        if (email == null || email.isBlank()
                || aliasId == null || aliasId.isBlank()) {
            throw new IllegalStateException(
                    "addy.io did not return valid alias details.");
        }

        if (repository.existsByAliasEmail(email)) {
            throw new IllegalStateException(
                    "This alias email already exists in PrivateMail.");
        }

        EmailAlias alias = new EmailAlias();

        alias.setWebsiteName(cleanName);
        alias.setWebsiteUrl(cleanUrl);
        alias.setAliasEmail(email);
        alias.setAddyAliasId(aliasId);
        alias.setActive(data.path("active").asBoolean(true));

        return repository.save(alias);
    }

    // Activate an alias in addy.io and update PostgreSQL
    public EmailAlias activateAlias(Long id) {

        EmailAlias alias = findAlias(id);

        if (!alias.isActive()) {
            addyApiService.activateAlias(alias.getAddyAliasId());
            alias.setActive(true);
        }

        return repository.save(alias);
    }

    // Deactivate an alias in addy.io and update PostgreSQL
    public EmailAlias deactivateAlias(Long id) {

        EmailAlias alias = findAlias(id);

        if (alias.isActive()) {
            addyApiService.deactivateAlias(alias.getAddyAliasId());
            alias.setActive(false);
        }

        return repository.save(alias);
    }

    // Delete an alias from addy.io and PostgreSQL
    public void deleteAlias(Long id) {

        EmailAlias alias = findAlias(id);

        addyApiService.deleteAlias(alias.getAddyAliasId());

        repository.delete(alias);
    }

    private EmailAlias findAlias(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Alias not found: " + id));
    }
}
