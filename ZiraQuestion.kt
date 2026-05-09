package com.jirashi.app

data class AnswerOption(
    val text: String,
    val type: ZiraType
)

data class ZiraQuestion(
    val question: String,
    val options: List<AnswerOption>
)
