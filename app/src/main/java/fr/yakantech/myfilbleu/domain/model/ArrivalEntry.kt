package fr.yakantech.myfilbleu.domain.model

/**
 * Objet représentant une arrivée.
 */
data class ArrivalEntry (
    /** Numéro de ligne du bus. */
    val lineNumber: String,

    /** Référence de la ligne. */
    val lineRef: String,

    /** Direction de la ligne. */
    val direction: String,   // TODO - a-t-on besoin ici de savoir la direction sous forme  0 - 1 ?

    /** Durée en minutes avant l'arrivée du bus. */
    val arrivalFromNow: List<Int>,

    /** Nom de l'arrêt concerné. */
    val stopName: String
) {
    // TODO - à implémenter pour que cela recupère les icons dans le répertoire sous forme svg / xml.
    /** Logo de la ligne de bus. */
    val logo: String
        get() = "app/src/main/res/drawable/ic_ligne_$lineNumber.xml"
}
