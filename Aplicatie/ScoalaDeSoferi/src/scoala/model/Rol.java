package scoala.model;

/** Rolurile posibile ale unui cont (corespund valorilor din Cont.rol). */
public enum Rol {
    CURSANT("cursant"),
    INSTRUCTOR("instructor"),
    ADMINISTRATOR("administrator");

    private final String valoareDb;

    Rol(String valoareDb) {
        this.valoareDb = valoareDb;
    }

    /** Valoarea exacta salvata in baza de date. */
    public String valoareDb() {
        return valoareDb;
    }

    /** Text pentru afisare in interfata. */
    public String eticheta() {
        return Character.toUpperCase(valoareDb.charAt(0)) + valoareDb.substring(1);
    }

    /** Converteste textul din baza de date in enum. */
    public static Rol dinDb(String valoare) {
        for (Rol rol : values()) {
            if (rol.valoareDb.equals(valoare)) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol necunoscut in baza de date: " + valoare);
    }
}
