
package com.privatemail.privatemail_backend;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aliases")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class EmailAliasController {

    private final EmailAliasService service;

    public EmailAliasController(EmailAliasService service) {
        this.service = service;
    }

    // Get all aliases
    @GetMapping
    public List<EmailAlias> getAllAliases() {
        return service.getAllAliases();
    }

    // Create a real alias through addy.io
    @PostMapping("/create")
    public EmailAlias createRealAlias(
            @RequestParam String websiteName,
            @RequestParam(required = false) String websiteUrl)
            throws Exception {

        return service.createAlias(websiteName, websiteUrl);
    }

    // Activate alias
    @PutMapping("/{id}/activate")
    public EmailAlias activateAlias(@PathVariable Long id) {
        return service.activateAlias(id);
    }

    // Deactivate alias
    @PutMapping("/{id}/deactivate")
    public EmailAlias deactivateAlias(@PathVariable Long id) {
        return service.deactivateAlias(id);
    }

    // Delete alias
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAlias(@PathVariable Long id) {
        service.deleteAlias(id);
    }
}
