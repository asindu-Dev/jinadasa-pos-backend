package com.asindu.jinadasa_pos.security;

import com.asindu.jinadasa_pos.config.AppProperties;
import com.asindu.jinadasa_pos.dto.request.CreateUserRequest;
import com.asindu.jinadasa_pos.enums.Role;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Creates the first owner from OWNER_USERNAME and OWNER_PASSWORD when no owner exists. */
@Slf4j
@Component
@RequiredArgsConstructor
public class OwnerBootstrap implements ApplicationRunner {
    private final AppProperties properties;
    private final UserRepository users;
    private final UserService userService;

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.OWNER)) {
            return;
        }
        AppProperties.Owner owner = properties.owner();
        if (owner == null || !StringUtils.hasText(owner.username()) || !StringUtils.hasText(owner.password())) {
            log.warn("No owner exists. Set OWNER_USERNAME and OWNER_PASSWORD, then restart.");
            return;
        }
        if (owner.password().length() < 8) {
            throw new IllegalStateException("OWNER_PASSWORD must have at least 8 characters");
        }
        userService.create(new CreateUserRequest(owner.username(), owner.password(), Role.OWNER));
        log.info("Created the first owner account");
    }
}
