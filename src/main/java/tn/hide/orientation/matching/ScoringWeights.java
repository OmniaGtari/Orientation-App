package tn.hide.orientation.matching;

/** Weights of the fit score. TODO(M6): tune and document. */
public record ScoringWeights(double fieldMatch, double levelMatch, double marginOverCutoff) {
    public static ScoringWeights defaults() { return new ScoringWeights(0.5, 0.3, 0.2); }
}
