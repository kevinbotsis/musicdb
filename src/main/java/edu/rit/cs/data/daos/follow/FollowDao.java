package edu.rit.cs.data.daos.follow;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * A follow DAO using Starbug to access the database.
 *
 * @author Selene Shen
 * @author Gavin Borne
 * @author Kevin Botsis
 */
public interface FollowDao {
  /**
   * Creates a new follow entry between the userFollowing and userFollowed.
   *
   * @param userFollowing The user that is following the other
   * @param userFollowed The user that is being followed by the other
   * @return Whether or not the follow was successful
   */
  boolean followUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException;

  /**
   * Deletes a follow entry between the userFollowing and userFollowed.
   *
   * @param userFollowing The user that is/was following the other
   * @param userFollowed The user that is being unfollowed by the other
   * @return Whether or not the unfollow was successful
   */
  boolean unfollowUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException;

  /**
   * Searches for a username to be followed based off the given email.
   *
   * @param email Email of the account to be searched
   * @return ArrayList of the username associated with the email that can be followed. Includes
   *     already following users.
   */
  @NonNull
  Optional<User> searchByEmail(@NonNull String email) throws DatabaseErrorException;

  /**
   * Gets the number of users following a given user.
   *
   * @param username Username of the user who is being followed
   * @return Integer containing the number of followers.
   */
  @NonNull
  Integer numberFollowing(@NonNull String username) throws DatabaseErrorException;

  /**
   * Gets the number of users being followed by a given user.
   *
   * @param username Username of the user who is following
   * @return Integer containing the number of users followed.
   */
  @NonNull
  Integer numberFollowed(@NonNull String username) throws DatabaseErrorException;

  /**
   * Lists all users that a user is currently following.
   *
   * @param username username of the user to be searched.
   * @return arraylist of every user that is being followed by the given username.
   */
  @NonNull
  List<String> listFollow(@NonNull String username) throws DatabaseErrorException;

  /**
   * Checks if a user is following another user.
   *
   * @param userFollowing The username of the follower.
   * @param userFollowed The username of the followed user.
   * @return True if userFollowing follows userFollowed.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean isFollowing(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException;
}
