package edu.rit.cs.services;

import edu.rit.cs.data.daos.follow.FollowDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * Service layer for user-related operations including follow/unfollow and user search.
 *
 * @author Selene Shen
 * @author Kevin Botsis
 */
public class UserService extends AppService {
  private final @NonNull FollowDao followDao;

  /**
   * Creates a new UserService.
   *
   * @param followDao The DAO for follow operations.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public UserService(@NonNull FollowDao followDao) {
    this.followDao = followDao;
  }

  /**
   * Follow a user.
   *
   * @param userFollowing The username of the user doing the following.
   * @param userFollowed The username of the user being followed.
   * @return True if successful, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  public boolean followUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    return followDao.followUser(userFollowing, userFollowed);
  }

  /**
   * Unfollow a user.
   *
   * @param userFollowing The username of the user doing the unfollowing.
   * @param userFollowed The username of the user being unfollowed.
   * @return True if successful, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  public boolean unfollowUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    return followDao.unfollowUser(userFollowing, userFollowed);
  }

  /**
   * Check if a user is following another user.
   *
   * @param userFollowing The username of the follower.
   * @param userFollowed The username of the followed user.
   * @return True if userFollowing follows userFollowed.
   * @throws DatabaseErrorException If there is a database error.
   */
  public boolean isFollowing(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    return this.followDao.isFollowing(userFollowing, userFollowed);
  }

  /**
   * Search for a user by email.
   *
   * @param email The email to search for.
   * @return The matching user if found, otherwise empty.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull Optional<User> searchByEmail(@NonNull String email)
      throws DatabaseErrorException {
    return followDao.searchByEmail(email);
  }

  /**
   * Lists all users that a user is currently following.
   *
   * @param username The username of the user to be searched.
   * @return A list of every user that is being followed by the given username.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull List<String> listFollowing(@NonNull String username)
      throws DatabaseErrorException {
    return followDao.listFollow(username);
  }

  /**
   * Gets the number of users following a given user.
   *
   * @param username username of the user who is being followed
   * @return Integer containing the number of followers.
   */
  public @NonNull Integer numberFollowing(@NonNull String username) throws DatabaseErrorException {
    return followDao.numberFollowing(username);
  }

  /**
   * Gets the number of users being followed by a given user.
   *
   * @param username Username of the user who is following
   * @return Integer containing the number of users followed.
   */
  public @NonNull Integer numberFollowed(@NonNull String username) throws DatabaseErrorException {
    return followDao.numberFollowing(username);
  }
}
