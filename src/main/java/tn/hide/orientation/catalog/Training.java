package tn.hide.orientation.catalog;

import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
public class Training extends Opportunity {
    protected Training() {}
    public Training(String title, String description, Level level, String location,
                    LocalDate deadline, String link, Provider provider) {
        super(title, description, level, location, deadline, link, provider);
    }
    @Override public String getType() { return "TRAINING"; }
}
