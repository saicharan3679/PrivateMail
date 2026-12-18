
package com.privatemail.privatemail_backend;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailAliasRepository
        extends JpaRepository<EmailAlias, Long> {

    Optional<EmailAlias> findByAliasEmail(String aliasEmail);

    boolean existsByAliasEmail(String aliasEmail);
}
