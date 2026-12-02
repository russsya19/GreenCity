package greencity.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import greencity.enums.AchievementAction;
import org.junit.jupiter.api.Test;

class HabitProgressEventTest {
    @Test
    void enrolledCreatesAssignEventWithPositivePointsRule() {
        HabitProgressEvent event = HabitProgressEvent.enrolled(1L, 2L);

        assertEquals(1L, event.userId());
        assertEquals(2L, event.habitId());
        assertEquals(AchievementAction.ASSIGN, event.achievementAction());
        assertEquals("DAYS_OF_HABIT_IN_PROGRESS", event.ratingPointsName());
    }

    @Test
    void undoneCreatesDeleteEventWithUndoPointsRule() {
        HabitProgressEvent event = HabitProgressEvent.undone(1L, 2L);

        assertEquals(AchievementAction.DELETE, event.achievementAction());
        assertEquals("UNDO_DAYS_OF_HABIT_IN_PROGRESS", event.ratingPointsName());
    }
}
