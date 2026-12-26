package dev.academy.service;

import static dev.academy.service.Failure.*;

import dev.academy.domain.*;
import dev.academy.repo.*;
import dev.academy.service.Inputs.*;
import dev.academy.service.Views.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PeopleService {
  private final UserRepository users;
  private final ProfileRepository profiles;

  public List<UserView> list() {
    return users.findAll().stream().map(UserView::of).toList();
  }

  public UserView get(Long id) {
    return UserView.of(require(users, id, "User"));
  }

  @Transactional
  public UserView create(Person data) {
    conflict(
        users.existsByEmail(data.email().toLowerCase(Locale.ROOT)), "Email already registered");
    User user = new User();
    user.setRole(data.role());
    return save(user, data);
  }

  @Transactional
  public UserView update(Long id, Person data) {
    User user = require(users, id, "User");
    check(user.getRole() == data.role(), "Existing user roles cannot be changed");
    return save(user, data);
  }

  private UserView save(User user, Person data) {
    user.setEmail(data.email().toLowerCase(Locale.ROOT));
    user.setName(data.name().strip());
    return UserView.of(users.save(user));
  }

  @Transactional
  public void delete(Long id) {
    users.delete(require(users, id, "User"));
    users.flush();
  }

  @Transactional
  public ProfileView profile(Long id, PersonalInfo data) {
    User owner = require(users, id, "User");
    Profile profile = owner.getProfile();
    if (profile == null) {
      profile = new Profile();
      profile.setUser(owner);
      owner.setProfile(profile);
    }
    profile.setBio(data.bio());
    profile.setAvatarUrl(data.avatarUrl());
    profiles.save(profile);
    return profile(id);
  }

  public ProfileView profile(Long id) {
    Profile p = require(users, id, "User").getProfile();
    if (p == null) throw new Failure(Kind.MISSING, "No profile for user " + id);
    return new ProfileView(p.getId(), id, p.getBio(), p.getAvatarUrl());
  }

  @Transactional
  public void removeProfile(Long id) {
    User user = require(users, id, "User");
    profile(id);
    user.setProfile(null);
  }
}
