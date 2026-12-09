package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.List;

@SuppressWarnings("resource")
public final class QuestionnairesModal extends BasePage {
    private final Runnable privacy;

    public QuestionnairesModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    private Locator dialog() {
        return page().getByRole(AriaRole.DIALOG).filter(new Locator.FilterOptions()
                .setHasText("List of Questionnaires"));
    }

    public Locator title() {
        return dialog().getByText("List of Questionnaires", new Locator.GetByTextOptions().setExact(true));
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
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    public String copyFirstQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().first());
    }

    public String copySecondQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(1));
    }

    public String copyThirdQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(2));
    }

    public String copyFourthQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(3));
    }

    public String copyFifthQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(4));
    }

    public String copySixthQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(5));
    }

    public String copySeventhQuestionnaireLink() {
        return copyQuestionnaireLink(copyButtons().nth(6));
    }

    private Locator copyButtons() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Clear").setExact(true));
    }

    private String copyQuestionnaireLink(Locator copyButton) {
        page().context().grantPermissions(List.of("clipboard-read", "clipboard-write"));
        copyButton.click();
        page().waitForCondition(() -> !clipboardText().isBlank());
        return clipboardText();
    }

    public QuestionnairePage openCopiedQuestionnaire(String questionnaireUrl) {
        Page questionnaire = page().context().newPage();
        questionnaire.navigate(questionnaireUrl);
        return new QuestionnairePage(questionnaire, routes());
    }

    private String clipboardText() {
        return (String) page().evaluate("() => navigator.clipboard.readText()");
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
    }
}
