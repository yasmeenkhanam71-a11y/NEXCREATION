package com.example

import com.example.ui.components.VoiceQuizCommand
import com.example.ui.components.VoiceQuizCommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceQuizCommandParserTest {

    private val sampleOptions = listOf(
        "A. Newton's First Law of Inertia",
        "B. Conservation of Angular Momentum",
        "C. Second Law of Thermodynamics",
        "D. Gauss's Law of Electrostatics"
    )

    @Test
    fun parsesExplicitOptionLetters() {
        assertEquals(0, (VoiceQuizCommandParser.parse("Option A", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(1, (VoiceQuizCommandParser.parse("Answer B", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(2, (VoiceQuizCommandParser.parse("Choice C", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(3, (VoiceQuizCommandParser.parse("My answer is D", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
    }

    @Test
    fun parsesOrdinalsAndPhoneticHomophones() {
        assertEquals(0, (VoiceQuizCommandParser.parse("First", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(1, (VoiceQuizCommandParser.parse("Bee", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(2, (VoiceQuizCommandParser.parse("Sea", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(3, (VoiceQuizCommandParser.parse("Dee", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
        assertEquals(2, (VoiceQuizCommandParser.parse("Choice 3", sampleOptions) as VoiceQuizCommand.SelectOption).optionIndex)
    }

    @Test
    fun parsesFuzzyOptionTextMatch() {
        val cmd = VoiceQuizCommandParser.parse("Conservation of angular momentum", sampleOptions)
        assertTrue(cmd is VoiceQuizCommand.SelectOption)
        assertEquals(1, (cmd as VoiceQuizCommand.SelectOption).optionIndex)
    }

    @Test
    fun parsesNumericAnswers() {
        val decimal = VoiceQuizCommandParser.parse("9.8", emptyList(), expectsNumeric = true)
        assertTrue(decimal is VoiceQuizCommand.NumericAnswer)
        assertEquals("9.8", (decimal as VoiceQuizCommand.NumericAnswer).value)

        val negative = VoiceQuizCommandParser.parse("minus 3 point 5", emptyList(), expectsNumeric = true)
        assertTrue(negative is VoiceQuizCommand.NumericAnswer)
        assertEquals("-3.5", (negative as VoiceQuizCommand.NumericAnswer).value)

        val spoken = VoiceQuizCommandParser.parse("forty two", emptyList(), expectsNumeric = true)
        assertTrue(spoken is VoiceQuizCommand.NumericAnswer)
        assertEquals("42", (spoken as VoiceQuizCommand.NumericAnswer).value)
    }

    @Test
    fun parsesQuizControlAndNavigationCommands() {
        assertEquals(VoiceQuizCommand.NextQuestion, VoiceQuizCommandParser.parse("next question", sampleOptions))
        assertEquals(VoiceQuizCommand.PreviousQuestion, VoiceQuizCommandParser.parse("go back", sampleOptions))
        assertEquals(VoiceQuizCommand.RepeatQuestion, VoiceQuizCommandParser.parse("repeat question", sampleOptions))
        assertEquals(VoiceQuizCommand.SubmitQuiz, VoiceQuizCommandParser.parse("grade my quiz", sampleOptions))
        assertEquals(VoiceQuizCommand.RetryQuiz, VoiceQuizCommandParser.parse("try again", sampleOptions))
        assertEquals(VoiceQuizCommand.StopVoiceMode, VoiceQuizCommandParser.parse("stop voice", sampleOptions))
    }

    @Test
    fun buildsNaturalSpeechPromptAndGradingFeedback() {
        val promptScript = VoiceQuizCommandParser.buildQuestionSpeechPrompt(
            questionNumber = 1,
            totalQuestions = 5,
            prompt = "Which law explains inertia?",
            options = sampleOptions
        )
        assertTrue(promptScript.contains("Question 1 of 5"))
        assertTrue(promptScript.contains("Option A: Newton's First Law of Inertia"))
        assertTrue(promptScript.contains("Say Option A, B, C, or D"))

        val correctSpeech = VoiceQuizCommandParser.buildGradingFeedbackSpeech(
            selectedLabel = "Option A",
            isCorrect = true,
            correctLabel = "Option A",
            explanation = "Objects resist changes in velocity unless acted on by a net force."
        )
        assertTrue(correctSpeech.contains("Option A. Correct!"))

        val incorrectSpeech = VoiceQuizCommandParser.buildGradingFeedbackSpeech(
            selectedLabel = "Option C",
            isCorrect = false,
            correctLabel = "Option A",
            explanation = "Inertia is described by Newton's First Law."
        )
        assertTrue(incorrectSpeech.contains("Not quite. The correct answer is Option A"))
    }
}
