package com.gymlog.app.domain.model

import java.time.LocalDate

object DailyQuotes {
    val quotes = listOf(
        "Discipline is choosing between what you want now and what you want most.",
        "Small daily improvements over time lead to stunning results.",
        "Action creates momentum. Show up today.",
        "The body achieves what the mind believes.",
        "Consistency is the DNA of mastery.",
        "You don't have to be extreme, just consistent.",
        "Strength does not come from what you can do, but overcoming what you thought you couldn't.",
        "Focus on progress, not perfection.",
        "Your only limit is you.",
        "Success starts with self-discipline.",
        "Energy flows where focus goes.",
        "Make today count.",
        "Every workout is a step closer to your best self.",
        "Fall in love with the process and the results will come.",
        "The best investment you can make is in yourself.",
        "Show up for yourself today.",
        "Hard work beats talent when talent doesn't work hard.",
        "Great things never come from comfort zones.",
        "It never gets easier, you just get better.",
        "Today's effort is tomorrow's strength.",
        "A one-hour workout is 4% of your day. No excuses.",
        "Believe you can and you're halfway there.",
        "Don't count the days, make the days count.",
        "The pain you feel today will be the strength you feel tomorrow.",
        "Push harder than yesterday if you want a different tomorrow.",
        "Start where you are. Use what you have. Do what you can.",
        "Dedication sees results where hesitation sees obstacles.",
        "Every rep counts. Make them matter.",
        "Champions keep playing until they get it right.",
        "The secret of getting ahead is getting started.",
        "Turn your excuses into your reasons.",
        "What hurts today makes you stronger tomorrow.",
        "You are stronger than you think.",
        "Strive for progress, not perfection.",
        "Success is the sum of small efforts repeated daily.",
        "Wake up with determination. Go to bed with satisfaction.",
        "Your future self will thank you for today's effort.",
        "Train your mind, and your body will follow.",
        "Strength begins in the mind.",
        "One workout at a time, one day at a time."
    )

    fun getDailyQuote(dayOfYear: Int = LocalDate.now().dayOfYear): String {
        val index = (dayOfYear % quotes.size + quotes.size) % quotes.size
        return quotes[index]
    }
}
