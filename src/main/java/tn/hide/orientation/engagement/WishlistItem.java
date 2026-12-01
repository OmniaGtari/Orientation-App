package tn.hide.orientation.engagement;

import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.catalog.Opportunity;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class WishlistItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne private Student student;
    @ManyToOne private Opportunity opportunity;
    private int rank;
    @Enumerated(EnumType.STRING) private WishlistStatus status = WishlistStatus.INTERESTED;
    private Instant addedAt = Instant.now();
    protected WishlistItem() {}
    public WishlistItem(Student s, Opportunity o, int rank) { student = s; opportunity = o; this.rank = rank; }
    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Opportunity getOpportunity() { return opportunity; }
    public int getRank() { return rank; }
    public WishlistStatus getStatus() { return status; } public void setStatus(WishlistStatus s) { status = s; }
    public Instant getAddedAt() { return addedAt; }
}
