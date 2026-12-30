package expert.nbt.nutrimind.support;

import expert.nbt.nutrimind.config.SoloRoleData;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;

public record SoloRoleAssertions(EditingRoomPage room, Language language) {
    public void assertHighlighted(String role) {
        UiAssertions.visible(room.selectedRole(role), "the selected role is highlighted: " + role);
    }

    public void assertGoalMatchesCard(String role) {
        UiAssertions.text(room.goal(language), room.roleGoal(role), "Goal matches the role card: " + role);
    }

    public void assertDescriptionMatchesRole(String role) {
        UiAssertions.containsText(room.goalDescription(language), SoloRoleData.descriptionFor(role),
                "Goal description matches the role: " + role);
    }
}
