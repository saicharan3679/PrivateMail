package com.privatemail.privatemail_backend;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

@RestController
public class AddyTestController {

    private final AddyApiService addyApiService;
    private final EmailAliasService emailAliasService;
    private final ObjectMapper objectMapper;

    public AddyTestController(
            AddyApiService addyApiService,
            EmailAliasService emailAliasService,
            ObjectMapper objectMapper) {

        this.addyApiService = addyApiService;
        this.emailAliasService = emailAliasService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/api/health/addy")
    public String checkAddyConnection() {
        try {
            addyApiService.getTokenDetails();
            return "PrivateMail connected to addy.io successfully";
        } catch (Exception e) {
            return "addy.io connection failed. Check backend logs.";
        }
    }

    @GetMapping("/api/health/addy/domains")
    public String getAddyDomains() {
        try {
            return addyApiService.getDomainOptions();
        } catch (Exception e) {
            return "Could not retrieve addy.io domain options.";
        }
    }

    @PostMapping("/api/health/addy/create-test-alias")
    public String createTestAlias(
            @RequestParam String websiteName) {
        return addyApiService.createAlias(websiteName);
    }

    @PostMapping("/api/health/addy/sync-alias")
    public EmailAlias syncAlias(
            @RequestParam String aliasId,
            @RequestParam String websiteName) throws Exception {

        String response = addyApiService.getAlias(aliasId);

        JsonNode root = objectMapper.readTree(response);
        JsonNode data = root.path("data");

        EmailAlias alias = new EmailAlias();

        alias.setWebsiteName(websiteName);
        alias.setAliasEmail(data.path("email").asText());
        alias.setAddyAliasId(data.path("id").asText());
        alias.setActive(data.path("active").asBoolean());

        return emailAliasService.saveAlias(alias);
    }
}