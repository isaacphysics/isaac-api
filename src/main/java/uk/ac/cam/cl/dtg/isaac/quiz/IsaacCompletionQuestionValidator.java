package uk.ac.cam.cl.dtg.isaac.quiz;

import uk.ac.cam.cl.dtg.isaac.dos.IsaacCompletionQuestion;
import uk.ac.cam.cl.dtg.isaac.dos.QuestionValidationResponse;
import uk.ac.cam.cl.dtg.isaac.dos.content.Choice;
import uk.ac.cam.cl.dtg.isaac.dos.content.Question;

import java.util.Date;
import java.util.Objects;

/**
 * Validator for IsaacCompletionQuestions: an "I have completed this section" checkbox, so there is nothing to mark.
 * Accepts only an empty Choice as a valid answer.
 */
public class IsaacCompletionQuestionValidator implements IValidator {

    @Override
    public final QuestionValidationResponse validateQuestionResponse(final Question question, final Choice answer) {
        Objects.requireNonNull(question);
        Objects.requireNonNull(answer);

        if (!(question instanceof IsaacCompletionQuestion)) {
            throw new IllegalArgumentException(String.format(
                    "This validator only works with IsaacCompletionQuestions (%s is not CompletionQuestion)",
                    question.getId()));
        }

        // Simple validation: empty Choice only, so as to not store any arbitrary data sent by the user.
        boolean hasValue = answer.getValue() != null && !answer.getValue().isEmpty();
        boolean hasChildren = answer.getChildren() != null && !answer.getChildren().isEmpty();
        if (answer.getClass() != Choice.class || hasValue || hasChildren) {
            throw new IllegalArgumentException(String.format(
                    "Expected an empty Choice for IsaacCompletionQuestion: %s. Received (%s) ", question.getId(),
                    answer.getClass()));
        }

        return new QuestionValidationResponse(question.getId(), answer, true, question.getDefaultFeedback(), new Date());
    }
}
