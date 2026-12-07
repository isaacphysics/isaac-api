package uk.ac.cam.cl.dtg.isaac.quiz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.cam.cl.dtg.isaac.api.managers.GameManager;
import uk.ac.cam.cl.dtg.isaac.dos.IsaacCompletionQuestion;
import uk.ac.cam.cl.dtg.isaac.dos.IsaacMultiChoiceQuestion;
import uk.ac.cam.cl.dtg.isaac.dos.QuestionValidationResponse;
import uk.ac.cam.cl.dtg.isaac.dos.content.Choice;
import uk.ac.cam.cl.dtg.isaac.dos.content.Content;
import uk.ac.cam.cl.dtg.isaac.dos.content.ContentBase;
import uk.ac.cam.cl.dtg.isaac.dos.content.StringChoice;
import uk.ac.cam.cl.dtg.isaac.dto.IsaacCompletionQuestionDTO;
import uk.ac.cam.cl.dtg.isaac.dto.IsaacMultiChoiceQuestionDTO;
import uk.ac.cam.cl.dtg.isaac.dto.IsaacQuestionPageDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentBaseDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.QuestionDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Small test class for the Completion Question Validator class.
 *
 */
public class IsaacCompletionQuestionValidatorTest {
    private IsaacCompletionQuestionValidator questionValidator;
    private IsaacCompletionQuestion question;

    @BeforeEach
    public final void setUp() {
        questionValidator = new IsaacCompletionQuestionValidator();
        question = new IsaacCompletionQuestion();
        question.setId("page|section_complete");
    }

    @Test
    public final void emptyChoice_IsCorrect_WithDefaultFeedbackAsExplanation() {
        Content feedback = new Content("Good Job!");
        question.setDefaultFeedback(feedback);

        QuestionValidationResponse questionValidationResponse =
                questionValidator.validateQuestionResponse(question, new Choice());

        assertTrue(questionValidationResponse.isCorrect());
        assertEquals("page|section_complete", questionValidationResponse.getQuestionId());
        assertSame(feedback, questionValidationResponse.getExplanation());
    }

    @Test
    public final void otherQuestionType_IsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> questionValidator.validateQuestionResponse(new IsaacMultiChoiceQuestion(), new Choice()));
        assertTrue(exception.getMessage().contains("only works with IsaacCompletionQuestions"));
    }

    @Test
    public final void choiceWithValue_IsRejected() {
        Choice answer = new Choice();
        answer.setValue("completed");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> questionValidator.validateQuestionResponse(question, answer));
        assertTrue(exception.getMessage().contains("Expected an empty Choice for IsaacCompletionQuestion"));
    }

    @Test
    public final void choiceWithChildren_IsRejected() {
        Choice answer = new Choice();
        answer.setChildren(List.<ContentBase>of(new Content("some data")));

        assertThrows(IllegalArgumentException.class, () -> questionValidator.validateQuestionResponse(question, answer));
    }

    @Test
    public final void choiceSubclass_IsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> questionValidator.validateQuestionResponse(question, new StringChoice()));
    }

    @Test
    public final void completionQuestions_AreMarkableQuestionParts() {

        //Create two questions, put them in an accordion, and test that both count as markable parts, so that a page
        //isn't complete until its completion questions are answered too
        IsaacMultiChoiceQuestionDTO multiChoice = new IsaacMultiChoiceQuestionDTO();
        multiChoice.setId("page|multi_choice");

        IsaacCompletionQuestionDTO completion = new IsaacCompletionQuestionDTO();
        completion.setId("page|section_complete");

        ContentDTO firstSection = new ContentDTO();
        firstSection.setChildren(List.<ContentBaseDTO>of(multiChoice));
        ContentDTO secondSection = new ContentDTO();
        secondSection.setChildren(List.<ContentBaseDTO>of(completion));
        ContentDTO accordion = new ContentDTO();
        accordion.setChildren(List.<ContentBaseDTO>of(firstSection, secondSection));
        IsaacQuestionPageDTO page = new IsaacQuestionPageDTO();
        page.setChildren(List.<ContentBaseDTO>of(accordion));

        List<QuestionDTO> markableParts = GameManager.getAllMarkableQuestionPartsDFSOrder(page);

        assertEquals(List.of(multiChoice, completion), markableParts);

    }

}
