package expert.nbt.nutrimind.pages.referrals;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.components.ClipboardComponent;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.LinkContract;
import java.util.List;

@SuppressWarnings("resource")
public final class QuestionnairesModal extends BasePage {
    private static final List<String> QUESTIONNAIRE_TITLES = List.of(
            "1. What is your body telling you?",
            "2. Where does your energy go?",
            "3. Why do you wake up tired?",
            "4. Why does your weight go up even if you eat very little?",
            "5. Why does your stomach feel bloated by the evening, even when you haven't overeaten?",
            "6. Why have you started forgetting everyday things?",
            "7. Why does your face look tired even after resting?");
    private final Runnable privacy;
    private final DialogComponent dialog;
    private final ClipboardComponent clipboard;

    public QuestionnairesModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "List of Questionnaires");
        this.clipboard = new ClipboardComponent(page, routes);
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator copyButton() {
        return copyButtons().first();
    }

    public Locator closeButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Close").setExact(true));
    }

    public ChooseGameTypePage close() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    public String copyFirstQuestionnaireLink() {
        return copyQuestionnaireLink(1);
    }

    public String copySecondQuestionnaireLink() {
        return copyQuestionnaireLink(2);
    }

    public String copyQuestionnaireLink(int questionnaireNumber) {
        if (questionnaireNumber < 1 || questionnaireNumber > QUESTIONNAIRE_TITLES.size()) {
            throw new IllegalArgumentException("Questionnaire number is outside the supported range");
        }
        Locator button = copyButtons().nth(questionnaireNumber - 1);
        int availableButtons = copyButtons().count();
        if (availableButtons < questionnaireNumber) {
            throw new IllegalStateException("Questionnaire copy button is missing at the requested position");
        }
        String expectedTitle = QUESTIONNAIRE_TITLES.get(questionnaireNumber - 1);
        Locator matchingTitles = dialog().getByText(expectedTitle, new Locator.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
        if (matchingTitles.count() != 1) {
            throw new IllegalStateException("The requested questionnaire title is not uniquely displayed");
        }
        button.waitFor();
        return clipboard.copyFrom(button);
    }

    private Locator copyButtons() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Clear").setExact(true));
    }

    public QuestionnairePage openCopiedQuestionnaire(String questionnaireUrl) {
        LinkContract.requireHttpUrl(questionnaireUrl);
        Page questionnaire = page().context().newPage();
        try {
            questionnaire.navigate(questionnaireUrl);
        } catch (PlaywrightException failure) {
            throw new IllegalStateException("The copied questionnaire page could not be opened ("
                    + failure.getClass().getSimpleName() + ")");
        }
        return ready(new QuestionnairePage(questionnaire, routes()));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
    }
}
