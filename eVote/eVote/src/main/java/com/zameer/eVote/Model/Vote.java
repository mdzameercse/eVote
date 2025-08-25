package com.zameer.eVote.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "vote",
        uniqueConstraints = @UniqueConstraint(columnNames = {"election_id", "voterUsername"}))
@Getter @Setter
public class Vote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "election_id")
    private Election election;

    // We store username directly for simplicity; could be FK to User instead
    @Column(nullable = false)
    private String voterUsername;

    @ManyToOne(optional = false)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;
}
