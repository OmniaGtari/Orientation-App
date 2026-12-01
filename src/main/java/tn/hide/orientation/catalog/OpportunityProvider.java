package tn.hide.orientation.catalog;

import java.util.List;

/** Provided interface of the Catalog component (component diagram). */
public interface OpportunityProvider {
    List<Opportunity> findPublished();
}
