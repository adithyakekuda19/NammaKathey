package com.mindmatrix.nammakathey.data

import com.mindmatrix.nammakathey.model.District

/**
 * The spec calls for "Answer 3 questions to earn a Heritage Badge."
 * We build the 3 questions on-the-fly from what we know about each hero,
 * using other districts' heroes as wrong-answer distractors.
 *
 * This avoids hand-writing 31 × 3 questions and keeps the data file lean.
 */
object QuizGenerator {

    data class Question(
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int
    )

    fun buildQuiz(
        targetDistrict: District,
        allDistricts: List<District>,
        isKannada: Boolean
    ): List<Question> {
        val hero = targetDistrict.hero
        val others = allDistricts.filter { it.id != targetDistrict.id }
        val otherHeroes = others.map { it.hero.displayName(isKannada) }.shuffled().distinct()
        val otherDistricts = others.map { it.displayName(isKannada) }.shuffled().distinct()

        // Q1: Who is the famous hero of <district>?
        val q1Prompt = if (isKannada)
            "${targetDistrict.displayName(true)} ಜಿಲ್ಲೆಯ ಪ್ರಸಿದ್ಧ ವೀರ ಯಾರು?"
        else
            "Who is the famous hero of ${targetDistrict.displayName(false)}?"
        val q1Correct = hero.displayName(isKannada)
        val q1Options = (otherHeroes.take(3) + q1Correct).shuffled()
        val q1 = Question(q1Prompt, q1Options, q1Options.indexOf(q1Correct))

        // Q2: What was <hero> known as?  (their title)
        val q2Prompt = if (isKannada)
            "${hero.displayName(true)} ಯಾವುದಕ್ಕಾಗಿ ಪ್ರಸಿದ್ಧರು?"
        else
            "What was ${hero.displayName(false)} known as?"
        val q2Correct = hero.displayTitle(isKannada)
        val distractorTitles = others.map { it.hero.displayTitle(isKannada) }
            .shuffled().distinct().filter { it != q2Correct }.take(3)
        val q2Options = (distractorTitles + q2Correct).shuffled()
        val q2 = Question(q2Prompt, q2Options, q2Options.indexOf(q2Correct))

        // Q3: From which district does <hero> come?
        val q3Prompt = if (isKannada)
            "${hero.displayName(true)} ಯಾವ ಜಿಲ್ಲೆಗೆ ಸಂಬಂಧಿಸಿದ್ದಾರೆ?"
        else
            "Which district is ${hero.displayName(false)} associated with?"
        val q3Correct = targetDistrict.displayName(isKannada)
        val q3Options = (otherDistricts.take(3) + q3Correct).shuffled()
        val q3 = Question(q3Prompt, q3Options, q3Options.indexOf(q3Correct))

        return listOf(q1, q2, q3)
    }
}
