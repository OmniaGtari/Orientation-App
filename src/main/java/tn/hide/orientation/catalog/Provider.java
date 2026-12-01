package tn.hide.orientation.catalog;

import jakarta.persistence.*;

/** Plain data, not a user (guideline section 1). */
@Entity
public class Provider {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    private String type;
    private String city;
    private String website;

    protected Provider() {}
    public Provider(String name, String type, String city, String website) {
        this.name = name; this.type = type; this.city = city; this.website = website;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getCity() { return city; }
    public String getWebsite() { return website; }
}
