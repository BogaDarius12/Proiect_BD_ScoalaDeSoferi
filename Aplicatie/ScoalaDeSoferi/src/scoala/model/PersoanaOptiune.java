package scoala.model;

/** Un cursant sau un instructor, afisat intr-o lista derulanta (ex: la adaugarea unei indisponibilitati). */
public record PersoanaOptiune(boolean instructor, int id, String nume) {

    @Override
    public String toString() {
        return nume + (instructor ? " (instructor)" : " (cursant)");
    }
}
