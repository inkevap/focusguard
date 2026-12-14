package com.focusguard.model

/** Categorías de apps y webs que se pueden bloquear de una vez (A12). Los ids son los de `apps_webs_categories.csv`. */
enum class AppCategory(val id: String) {
    SOCIAL("social"),
    VIDEO("video"),
    COMMUNICATION("communication"),
    SHOPPING("shopping"),
    MUSIC("music"),
    PHOTO("photo"),
    GAMES("games"),
    NEWS("news"),
    DATING("dating"),
    TRAVEL("travel"),
    EDUCATION("education"),
}
