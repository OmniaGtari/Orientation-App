package tn.hide.orientation.catalog;

import java.time.LocalDate;

/** Creates the right Opportunity subclass from admin form data (sequence: Admin publishes). */
public class OpportunityFactory {
    public static Opportunity create(String type, String title, String description, Level level,
                                     String location, LocalDate deadline, String link, Provider provider) {
        return switch (type.toUpperCase()) {
            case "PROGRAM" -> new Program(title, description, level, location, deadline, link, provider);
            case "TRAINING" -> new Training(title, description, level, location, deadline, link, provider);
            case "SCHOLARSHIP" -> new Scholarship(title, description, level, location, deadline, link, provider);
            default -> throw new IllegalArgumentException("Unknown opportunity type: " + type);
        };
    }
}
