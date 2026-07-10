package com.deepseed.safeher.education

data class MythFact(
    val myth: String,
    val fact: String,
)

data class SurvivorStory(
    val title: String,
    val story: String,
)

data class RelationshipSign(
    val sign: String,
    val isHealthy: Boolean,
)

object EducationContent {

    val mythsAndFacts = listOf(
        MythFact(
            myth = "If he hits you, it means he loves you and is just passionate.",
            fact = "Love does not hurt. Violence is never a sign of love, it is a sign of control.",
        ),
        MythFact(
            myth = "What you wear can cause someone to assault you.",
            fact = "Assault is caused by the choice of the person who commits it, never by clothing.",
        ),
        MythFact(
            myth = "It's a private family matter, so outsiders should stay quiet.",
            fact = "Abuse is a crime no matter who is involved. You are allowed to ask for help.",
        ),
        MythFact(
            myth = "If she stays, it can't be that bad.",
            fact = "Many survivors stay due to fear, finances, children, or safety risks when leaving.",
        ),
        MythFact(
            myth = "Only physical violence counts as abuse.",
            fact = "Emotional, financial, and psychological abuse are real and serious too.",
        ),
        MythFact(
            myth = "Reporting abuse means betraying your family.",
            fact = "Protecting yourself is never a betrayal. Your safety matters.",
        ),
    )

    val knowYourRights = listOf(
        "You have the right to live free from violence, threats, and abuse.",
        "You have the right to report an incident, with or without giving your name.",
        "As a minor, you have the right to protection regardless of who the abuser is, including family members.",
        "You have the right to seek medical attention after an assault, including emergency care.",
        "You have the right to request a protection order against an abuser.",
        "You have the right to legal aid support, even if you cannot afford a lawyer.",
        "Police are required to take your report seriously and document it properly.",
    )

    val survivorStories = listOf(
        SurvivorStory(
            title = "Amani's Story",
            story = "After years in an abusive marriage, Amani found the courage to reach out to a " +
                    "local shelter. With support, she rebuilt her life and now mentors other women taking " +
                    "their first steps toward safety.",
        ),
        SurvivorStory(
            title = "Faith's Journey",
            story = "As a teenager, Faith faced harassment at school that no one believed. She found " +
                    "the words to speak up through a school counselor, and today studies law, hoping to " +
                    "advocate for other girls.",
        ),
        SurvivorStory(
            title = "Zawadi's New Beginning",
            story = "Zawadi left an unsafe home with nothing but her phone. A local women's organization " +
                    "helped her find shelter and counseling. She now runs a small tailoring business and " +
                    "supports her children independently.",
        ),
    )

    val healthyVsUnhealthy = listOf(
        RelationshipSign(sign = "Respects your decisions and boundaries", isHealthy = true),
        RelationshipSign(sign = "Encourages you to see friends and family", isHealthy = true),
        RelationshipSign(sign = "Communicates calmly during disagreements", isHealthy = true),
        RelationshipSign(sign = "Supports your goals and independence", isHealthy = true),
        RelationshipSign(sign = "Controls who you talk to or where you go", isHealthy = false),
        RelationshipSign(sign = "Checks your phone or messages without permission", isHealthy = false),
        RelationshipSign(sign = "Blames you for their anger or actions", isHealthy = false),
        RelationshipSign(sign = "Threatens to hurt you, themselves, or others", isHealthy = false),
        RelationshipSign(sign = "Isolates you from friends or family", isHealthy = false),
    )
}
