package com.example.auth_service.Security;

import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import com.example.auth_service.UserClient;
import com.example.auth_service.UserCreateDTO;
import com.example.auth_service.UserDTO;
import com.example.auth_service.UserUpdateDTO;
import com.example.auth_service.Exceptions.ResourceNotFoundException;

import feign.FeignException;


@Service
public class CustomOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private static final Logger logger = LoggerFactory.getLogger(CustomOidcUserService.class);

    private final UserClient userClient;

     public CustomOidcUserService(UserClient userClient) {
        this.userClient = userClient;
    }


     @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        // Delegate to the default to pull claims from Google
        OidcUser oidcUser = new OidcUserService().loadUser(userRequest);

        String email = oidcUser.getAttribute("email");
       String givenName = Optional
    .ofNullable((String) oidcUser.getAttribute("given_name"))
    .orElse("");

String familyName = Optional
    .ofNullable((String) oidcUser.getAttribute("family_name"))
    .orElse("");


        logger.info("OIDC login for email={}", email);

        UserDTO existing = null;
        try {
            existing = userClient.findByEmail(email);
        } catch (FeignException.NotFound nf) {
            // not found → we'll create below
        }

        if (existing == null) {
            // ---- CREATE NEW USER ----
            logger.info("No user found for {}, creating new one", email);
            UserCreateDTO create = new UserCreateDTO();
            create.setEmail(email);
            create.setFirstName(givenName);
            create.setLastName(familyName);
            // must satisfy @Size(min=6)
            create.setPassword(UUID.randomUUID().toString());
            // match exactly the role names your user‐service seeded
            create.setRoleName("ROLE_STUDENT");

            UserDTO created = userClient.create(create);
            logger.info("Successfully created user id={} email={}", created.getId(), created.getEmail());
        } else {
            // ---- POSSIBLY UPDATE NAMES ----
            boolean needsUpdate = false;
            UserUpdateDTO upd = new UserUpdateDTO();
            upd.setFirstName(existing.getFirstName());
            upd.setLastName(existing.getLastName());
            upd.setRoleName(existing.getRoleName());

            if (!existing.getFirstName().equals(givenName)) {
                upd.setFirstName(givenName);
                needsUpdate = true;
            }
            if (!existing.getLastName().equals(familyName)) {
                upd.setLastName(familyName);
                needsUpdate = true;
            }

            if (needsUpdate) {
                userClient.update(existing.getId(), upd);
                logger.info("Updated user id={} with new name: {} {}", existing.getId(), givenName, familyName);
            } else {
                logger.info("No update needed for user id={}", existing.getId());
            }
        }

        // Return the original OidcUser so Spring Security can continue
        return oidcUser;
    }
}
