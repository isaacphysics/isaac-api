/*
 * Copyright 2021 Chris Purdy, 2022 James Sharkey
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 *
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package uk.ac.cam.cl.dtg.isaac.quiz;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.ac.cam.cl.dtg.isaac.dos.DndValidationResponse;
import uk.ac.cam.cl.dtg.isaac.dos.IsaacDndQuestion;
import uk.ac.cam.cl.dtg.isaac.dos.content.Choice;
import uk.ac.cam.cl.dtg.isaac.dos.content.Content;
import uk.ac.cam.cl.dtg.isaac.dos.content.DndChoice;
import uk.ac.cam.cl.dtg.isaac.dos.content.DndItem;
import uk.ac.cam.cl.dtg.isaac.dos.content.Question;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.lang.String.format;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_INCOMPLETE_ANSWER;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_NO_ANSWERS;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_NO_ANSWER_PROVIDED;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_NO_CHOICES;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_NO_CORRECT_ANSWERS;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_UNRECOGNISED_FORMAT;
import static uk.ac.cam.cl.dtg.isaac.api.Constants.FEEDBACK_UNRECOGNISED_ITEMS;

/** Validator that only provides functionality to validate Drag and drop questions. */
public class IsaacDndValidator implements IValidator {

    private static final Logger log = LoggerFactory.getLogger(IsaacDndValidator.class);

    @Override
    public final DndValidationResponse validateQuestionResponse(final Question question, final Choice answer) {
        List<String> problems = getProblemsWithQuestionOrChoice(question, answer);
        if (!problems.isEmpty()) {
            return new DndValidationResponse(question.getId(), answer, false, null, new Content(String.join("\n", problems)), new Date());
        }
        return getMarkedResponse((IsaacDndQuestion) question, (DndChoice) answer);
    }

    private DndValidationResponse getMarkedResponse(final IsaacDndQuestion question, final DndChoice answer) {
        List<Choice> orderedChoices = getOrderedChoices(question.getChoices());
        boolean detailedItemFeedback = question.getDetailedItemFeedback() != null && question.getDetailedItemFeedback();

        // These variables store the important features of the response we'll send.
        boolean isCorrect = false;
        Content feedback = null;

        // A question can have several correct choices, e.g. one per ordering of interchangeable items. 
        // This saves the one with the most correct items, rather than the one on the last place on the list 
        // in case it's not 100% correct.
        Map<String, Boolean> mostDropZonesCorrect = null;
        int bestMatchCount = -1;

        // For all the choices on this question...
        for (Choice choice : orderedChoices) {
            boolean submissionMatches = true;
            int matchCount = 0;
            DndChoice dndChoice = (DndChoice) choice;
            List<DndItem> expectedItems = dndChoice.getItems();
            List<DndItem> submittedItems = answer.getItems();

            if (submittedItems.size() < expectedItems.size()) {
                feedback = new Content(FEEDBACK_INCOMPLETE_ANSWER);
            }

            // ...decide if the provided answer matched it
            Map<String, Boolean> itemMatches = new HashMap<>();
            for (DndItem expectedItem : expectedItems) {
                // fetch the corresponding user answer by drop zone id
                DndItem submittedItem = answer.getItems().stream()
                    .filter(i -> i.getDropZoneId().equals(expectedItem.getDropZoneId()))
                    .findFirst().orElse(null);
                boolean itemMatch = submittedItem != null && submittedItem.getId().equals(expectedItem.getId());
                itemMatches.put(expectedItem.getDropZoneId(), itemMatch);
                if (itemMatch) {
                    matchCount++;
                } else {
                    submissionMatches = false;
                }
            }

            // only when the match count is more than the current max
            if (detailedItemFeedback && dndChoice.isCorrect() && matchCount > bestMatchCount) {
                bestMatchCount = matchCount;
                mostDropZonesCorrect = submittedItems.stream().collect(
                        Collectors.toMap(DndItem::getDropZoneId, i -> itemMatches.getOrDefault(i.getDropZoneId(), false)));
            }

            if (submissionMatches) {
                isCorrect = dndChoice.isCorrect();
                feedback = (Content) dndChoice.getExplanation();
                break;
            }
        }

        if (feedbackIsNullOrEmpty(feedback)) {
            feedback = question.getDefaultFeedback();
        }

        return new DndValidationResponse(question.getId(), answer, isCorrect, mostDropZonesCorrect, feedback, new Date());
    }

    private List<String> getProblemsWithQuestionOrChoice(final Question question, final Choice choice) {
        Objects.requireNonNull(question);
        Objects.requireNonNull(choice);

        if (!(choice instanceof DndChoice)) {
            throw new IllegalArgumentException(format("This validator only works with DndChoices (%s is not a DndChoice)", choice.getId()));
        }

        if (!(question instanceof IsaacDndQuestion)) {
            throw new IllegalArgumentException(format("This validator only works with IsaacDndQuestions (%s is not an IsaacDndQuestion)", question.getId()));
        }

        List<String> logMessages = new ArrayList<>();
        List<String> userMessages = new ArrayList<>();
        findProblemsWithQuestion((IsaacDndQuestion) question, logMessages, userMessages);
        logMessages.forEach(log::error);

        if (!userMessages.isEmpty()) {
            return userMessages.stream().distinct().toList();
        }

        findProblemsWithChoice((IsaacDndQuestion) question, (DndChoice) choice, getNumberOfGaps((IsaacDndQuestion) question),
                true, new ArrayList<>(), userMessages);
        return userMessages.stream().distinct().toList();
    }

    /**
     * Check for problems with a DnD question, including problems with its choices.
     *
     * @param question the question to validate
     * @return a list of problems, empty if no problems were found
     */
    public static List<String> getProblemsWithQuestion(final IsaacDndQuestion question) {
        List<String> logMessages = new ArrayList<>();
        findProblemsWithQuestion(question, logMessages, new ArrayList<>());
        return logMessages;
    }

    private static void findProblemsWithQuestion(final IsaacDndQuestion question, final List<String> logMessages,
                                                 final List<String> userMessages) {
        if (question.getItems() == null || question.getItems().isEmpty()) {
            logMessages.add(format("Drag-and-drop Question: %s does not have any items", question.getId()));
            userMessages.add(FEEDBACK_NO_CHOICES);
        }

        if (question.getChoices() == null || question.getChoices().isEmpty()) {
            logMessages.add(format("Drag-and-drop Question: %s does not have any choices", question.getId()));
            userMessages.add(FEEDBACK_NO_ANSWERS);
            return;
        }

        question.getChoices().stream().filter(c -> !(c instanceof DndChoice)).forEach(c -> {
            logMessages.add(format("Drag-and-drop Question: %s contains choice %d that is not a DnD choice", question.getId(), positionOf(question, c)));
            userMessages.add("This question contains at least one invalid answer.");
        });

        if (question.getChoices().stream().noneMatch(Choice::isCorrect)) {
            logMessages.add(format("Drag-and-drop Question: %s does not have any correct choices", question.getId()));
            userMessages.add(FEEDBACK_NO_CORRECT_ANSWERS);
        }

        Optional<Integer> numberOfGaps = getNumberOfGaps(question);
        question.getChoices().stream().filter(c -> c instanceof DndChoice).map(DndChoice.class::cast)
            .forEach(c -> findProblemsWithChoice(question, c, numberOfGaps, false, logMessages, userMessages));
    }

    private static int positionOf(final IsaacDndQuestion question, final Choice choice) {
        return IntStream.range(0, question.getChoices().size()).filter(i -> question.getChoices().get(i) == choice)
            .findFirst().orElse(-1) + 1;
    }

    private static Optional<Integer> getNumberOfGaps(final IsaacDndQuestion question) {
        return question.getChoices().stream()
            .filter(c -> c instanceof DndChoice dndChoice && dndChoice.isCorrect() && dndChoice.getItems() != null)
            .findFirst()
            .map(c -> ((DndChoice) c).getItems().size());
    }

    private static void findProblemsWithChoice(final IsaacDndQuestion question, final DndChoice choice, final Optional<Integer> numberOfGaps,
                                               final boolean isUserAnswer, final List<String> logMessages, final List<String> userMessages) {
        String logPrefix = format("Drag-and-drop Question: %s contains choice %d with ", question.getId(), positionOf(question, choice));

        if (choice.getItems() == null || choice.getItems().isEmpty()) {
            logMessages.add(logPrefix + "no items");
            userMessages.add(isUserAnswer ? FEEDBACK_NO_ANSWER_PROVIDED : "The question is invalid, because it has an empty answer.");
            return;
        }
        if (choice.getItems().stream().anyMatch(Objects::isNull)) {
            logMessages.add(logPrefix + "a missing item");
            userMessages.add(isUserAnswer ? "You provided an invalid answer." : "The question is invalid, because it has an invalid answer.");
            return; // Return early, the remaining checks can't handle missing items
        }
        if (choice.getItems().stream().anyMatch(i -> i.getClass() != DndItem.class)) {
            logMessages.add(logPrefix + "an invalid item");
            userMessages.add(isUserAnswer ? "You provided an invalid answer." : "The question is invalid, because it has an invalid answer.");
        }
        if (choice.getItems().stream().anyMatch(i -> i.getId() == null || i.getDropZoneId() == null
                || i.getId().isBlank() || i.getDropZoneId().isBlank())) {
            logMessages.add(logPrefix + "an item with an empty id or dropzone id");
            userMessages.add(isUserAnswer ? FEEDBACK_UNRECOGNISED_FORMAT : "The question is invalid, because it has an answer in an unrecognised format.");
        }
        if (question.getItems() != null && choice.getItems().stream().anyMatch(i -> !question.getItems().contains(i))) {
            logMessages.add(logPrefix + "an item that is not in the question's items");
            userMessages.add(isUserAnswer ? FEEDBACK_UNRECOGNISED_ITEMS : "The question is invalid, because it has an answer with unrecognised items.");
        }
        if (numberOfGaps.isPresent() && choice.getItems().size() > numberOfGaps.get()) {
            logMessages.add(logPrefix + "more items than there are gaps");
            userMessages.add(isUserAnswer ? "You provided an answer with more items than there are gaps." : "The question is invalid, because it has an answer with more items than there are gaps.");
        }
        List<String> dropZoneIds = choice.getItems().stream().map(DndItem::getDropZoneId).toList();
        if (dropZoneIds.size() != new HashSet<>(dropZoneIds).size()) {
            logMessages.add(logPrefix + "duplicate dropzone IDs");
            userMessages.add(isUserAnswer ? "You provided an answer with duplicate drop zones." : "The question is invalid, because it has an answer with duplicate drop zones.");
        }
    }
}
