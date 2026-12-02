package tn.hide.orientation.engagement;

public class OpportunityNotAvailableException extends RuntimeException {

    public OpportunityNotAvailableException(Long opportunityId) {
        super("Cette opportunité n'existe pas ou n'est plus ouverte aux candidatures.");
    }
}