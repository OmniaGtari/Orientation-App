package tn.hide.orientation.catalog;

import jakarta.persistence.*;

@Entity
public class RequiredDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    protected RequiredDocument() {}
    public RequiredDocument(String name) { this.name = name; }
    public String getName() { return name; }
}
