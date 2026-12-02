package tn.hide.orientation.engagement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.catalog.Opportunity;

@Entity
@Table(
        name = "wishlist_item",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wishlist_student_opportunity",
                columnNames = {"student_id", "opportunity_id"}
        )
)
public class WishlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    @Column(name = "item_rank", nullable = false)
    private int rank;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WishlistStatus status = WishlistStatus.INTERESTED;

    @Column(nullable = false, updatable = false)
    private Instant addedAt = Instant.now();

    protected WishlistItem() {}

    public WishlistItem(Student s, Opportunity o, int rank) {
        student = s;
        opportunity = o;
        this.rank = rank;
    }

    public Long getId() { return id; }

    public Student getStudent() { return student; }

    public Opportunity getOpportunity() { return opportunity; }

    public int getRank() { return rank; }

    void setRank(int rank) { this.rank = rank; }

    public WishlistStatus getStatus() { return status; }

    public void setStatus(WishlistStatus s) { status = s; }

    public Instant getAddedAt() { return addedAt; }

    public boolean isOpportunityOpen() { return opportunity != null && opportunity.isOpen(); }
}