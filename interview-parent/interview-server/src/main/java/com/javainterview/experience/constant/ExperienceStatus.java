package com.javainterview.experience.constant;

/**
 * 面经状态：0-待审，1-发布，2-驳回，3-下架。
 */
public final class ExperienceStatus {

    public static final int PENDING = 0;
    public static final int PUBLISHED = 1;
    public static final int REJECTED = 2;
    public static final int OFFLINE = 3;

    private ExperienceStatus() {
    }
}
