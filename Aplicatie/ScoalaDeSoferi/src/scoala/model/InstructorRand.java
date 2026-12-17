package scoala.model;

/** Un instructor impreuna cu numele contului sau, pentru afisare in tabel si in liste derulante. */
public record InstructorRand(int idInstructor, String nume, String prenume,
                             String numeUtilizator, String atestat) {

    /** Textul afisat in liste derulante. */
    @Override
    public String toString() {
        return nume + " " + prenume;
    }
}
