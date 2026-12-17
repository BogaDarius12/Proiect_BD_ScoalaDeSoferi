package scoala.model;

public record Sala(int id, String denumire, int capacitate) {

    @Override
    public String toString() {
        return denumire + " (locuri: " + capacitate + ")";
    }
}
