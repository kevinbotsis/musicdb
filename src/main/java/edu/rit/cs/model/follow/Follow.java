package edu.rit.cs.model.follow;

import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * Represents a follow relationship between two users.
 *
 * @author Selene Shen
 */
@ToString
public class Follow {
  private final @Getter @NonNull String userFollowing;
  private final @Getter @NonNull String userFollowed;

  public Follow(@NonNull String userFollowing, @NonNull String userFollowed) {
    this.userFollowing = userFollowing;
    this.userFollowed = userFollowed;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Follow follow = (Follow) o;
    return userFollowed.equals(follow.userFollowed) && userFollowing.equals(follow.userFollowing);
  }

  @Override
  public int hashCode() {
    return Objects.hash(userFollowing, userFollowed);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
