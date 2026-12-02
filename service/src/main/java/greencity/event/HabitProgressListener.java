package greencity.event;

import greencity.achievement.AchievementCalculation;
import greencity.dto.user.UserVO;
import greencity.enums.AchievementCategoryType;
import greencity.rating.RatingCalculation;
import greencity.repository.RatingPointsRepo;
import greencity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer of {@link HabitProgressEvent}: updates user rating and achievements.
 * Handled synchronously in the publisher's transaction, so behaviour is the
 * same as before the refactoring (ADR-001).
 */
@Component
@RequiredArgsConstructor
public class HabitProgressListener {
    private final UserService userService;
    private final RatingPointsRepo ratingPointsRepo;
    private final RatingCalculation ratingCalculation;
    private final AchievementCalculation achievementCalculation;

    /**
     * Applies rating points and recalculates achievements for the event.
     *
     * @param event {@link HabitProgressEvent}.
     */
    @EventListener
    public void onHabitProgress(HabitProgressEvent event) {
        UserVO userVO = userService.findById(event.userId());
        ratingCalculation.ratingCalculation(ratingPointsRepo.findByNameOrThrow(event.ratingPointsName()), userVO);
        achievementCalculation.calculateAchievement(userVO, AchievementCategoryType.HABIT,
            event.achievementAction(), event.habitId());
    }
}
