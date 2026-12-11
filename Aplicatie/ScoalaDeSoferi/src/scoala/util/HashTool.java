package scoala.util;

/**
 * Unealta TEMPORARA pentru teste in Etapa 1: afiseaza hash-ul unei parole,
 * ca sa poti insera manual conturi de test in DBeaver.
 * Se ruleaza cu argumentul = parola dorita (Run > Edit Configurations > Program arguments).
 * Se poate sterge dupa Etapa 2, cand conturile se creeaza din aplicatie.
 */
public class HashTool {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Foloseste: dai parola ca argument.");
            return;
        }
        System.out.println(Parole.hash(args[0]));
    }
}
