// LAB13 Sembai Aida IT1-2406-IS | Task 3: reservation entity
package kz.iitu.springlab.reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "member_name", nullable = false, length = 100)
    private String memberName;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean expired;

    protected Reservation() {
        // required by JPA
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public String getMemberName() { return memberName; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isExpired() { return expired; }
}
