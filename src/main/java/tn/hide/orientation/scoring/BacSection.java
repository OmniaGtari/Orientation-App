package tn.hide.orientation.scoring;

import jakarta.persistence.*;

@Entity
public class BacSection {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String code;
    private String name;
    protected BacSection() {}
    public BacSection(String code, String name) { this.code = code; this.name = name; }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
}
