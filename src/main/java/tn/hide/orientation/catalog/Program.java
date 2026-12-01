package tn.hide.orientation.catalog;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Program extends Opportunity {
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true) @JoinColumn(name = "program_id")
    private List<CutoffHistory> cutoffs = new ArrayList<>();
    protected Program() {}
    public Program(String title, String description, Level level, String location,
                   LocalDate deadline, String link, Provider provider) {
        super(title, description, level, location, deadline, link, provider);
    }
    public List<CutoffHistory> getCutoffs() { return cutoffs; }
    @Override public String getType() { return "PROGRAM"; }
}
