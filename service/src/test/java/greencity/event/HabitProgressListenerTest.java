package greencity.event;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import greencity.achievement.AchievementCalculation;
import greencity.dto.user.UserVO;
import greencity.entity.RatingPoints;
import greencity.enums.AchievementAction;
import greencity.enums.AchievementCategoryType;
import greencity.rating.RatingCalculation;
import greencity.repository.RatingPointsRepo;
import greencity.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HabitProgressListenerTest {
    @Mock
    private UserService userService;
    @Mock
    private RatingPointsRepo ratingPointsRepo;
    @Mock
    private RatingCalculation ratingCalculation;
    @Mock
    private AchievementCalculation achievementCalculation;
    @InjectMocks
    private HabitProgressListener listener;

    @Test
    void enrolledEventAppliesRatingThenAchievementAssign() {
        UserVO user = new UserVO();
        user.setId(1L);
        RatingPoints points = RatingPoints.builder().id(1L).name("DAYS_OF_HABIT_IN_PROGRESS").points(1).build();
        when(userService.findById(1L)).thenReturn(user);
        when(ratingPointsRepo.findByNameOrThrow("DAYS_OF_HABIT_IN_PROGRESS")).thenReturn(points);

        listener.onHabitProgress(HabitProgressEvent.enrolled(1L, 5L));

        InOrder order = inOrder(ratingCalculation, achievementCalculation);
        order.verify(ratingCalculation).ratingCalculation(points, user);
        order.verify(achievementCalculation)
            .calculateAchievement(user, AchievementCategoryType.HABIT, AchievementAction.ASSIGN, 5L);
    }

    @Test
    void undoneEventAppliesUndoRatingAndAchievementDelete() {
        UserVO user = new UserVO();
        user.setId(1L);
        RatingPoints points = RatingPoints.builder().id(2L).name("UNDO_DAYS_OF_HABIT_IN_PROGRESS").points(-1).build();
        when(userService.findById(1L)).thenReturn(user);
        when(ratingPointsRepo.findByNameOrThrow("UNDO_DAYS_OF_HABIT_IN_PROGRESS")).thenReturn(points);

        listener.onHabitProgress(HabitProgressEvent.undone(1L, 5L));

        verify(ratingCalculation).ratingCalculation(points, user);
        verify(achievementCalculation)
            .calculateAchievement(user, AchievementCategoryType.HABIT, AchievementAction.DELETE, 5L);
        verifyNoMoreInteractions(ratingCalculation, achievementCalculation);
    }
}
