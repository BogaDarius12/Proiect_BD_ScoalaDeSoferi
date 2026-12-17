package scoala.model;

/** Datele de baza ale unui cursant (profilul legat de un cont). */
public record CursantProfil(int idCursant, String nume, String prenume) {

    @Override
    public String toString() {
        return nume + " " + prenume;
    }
}
