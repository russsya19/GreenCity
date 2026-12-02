package greencity.event;

import greencity.enums.AchievementAction;

/**
 * Domain event published when a user's progress in a habit changes. Subscribers
 * (rating, achievements, ...) react to it without {@code HabitAssignService}
 * knowing about them.
 *
 * @param userId             id of the user whose progress changed.
 * @param habitId            id of the habit.
 * @param achievementAction  action that is passed to achievement calculation.
 * @param ratingPointsName   name of the rating points rule to apply.
 */
public record HabitProgressEvent(Long userId, Long habitId, AchievementAction achievementAction,
    String ratingPointsName) {
    public static final String DAYS_IN_PROGRESS = "DAYS_OF_HABIT_IN_PROGRESS";
    public static final String UNDO_DAYS_IN_PROGRESS = "UNDO_DAYS_OF_HABIT_IN_PROGRESS";

    /**
     * Creates event for enrolling a habit day.
     *
     * @param userId  user id.
     * @param habitId habit id.
     * @return event.
     */
    public static HabitProgressEvent enrolled(Long userId, Long habitId) {
        return new HabitProgressEvent(userId, habitId, AchievementAction.ASSIGN, DAYS_IN_PROGRESS);
    }

    /**
     * Creates event for undoing a habit day (unenroll or delete).
     *
     * @param userId  user id.
     * @param habitId habit id.
     * @return event.
     */
    public static HabitProgressEvent undone(Long userId, Long habitId) {
        return new HabitProgressEvent(userId, habitId, AchievementAction.DELETE, UNDO_DAYS_IN_PROGRESS);
    }
}
