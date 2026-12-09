package fr.paris8.machinelink.data

enum class ModeMachine {
    AUTO,
    MANUEL;

    fun toFirebaseString(): String {
        return when (this) {
            AUTO -> "auto"
            MANUEL -> "manuel"
        }
    }

    companion object {
        fun fromFirebaseString(value: String?): ModeMachine {
            return if (value.equals("manuel", ignoreCase = true)) {
                MANUEL
            } else {
                AUTO
            }
        }
    }
}
