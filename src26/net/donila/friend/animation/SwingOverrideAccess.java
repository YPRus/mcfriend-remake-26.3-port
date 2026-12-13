package net.donila.friend.animation;

/**
 * Duck interface for pushing a swing progress into a vanilla living entity.
 *
 * <p>It lives outside the mixin package on purpose: Mixin refuses to let ordinary code reference
 * classes inside a package declared by a mixin config, and the window/doll copies cast entities to
 * this interface. {@code SwingOverrideMixin} implements it.
 */
public interface SwingOverrideAccess {
    void mcfriend$swingOverride(float value);

    float mcfriend$swingOverrideValue();
}
