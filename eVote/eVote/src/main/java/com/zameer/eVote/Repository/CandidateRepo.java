package com.zameer.eVote.Repository;

import com.zameer.eVote.Model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateRepo extends JpaRepository<Candidate, Long> {
    List<Candidate> findByElectionId(Long electionId);
    Optional<Candidate> findByIdAndElectionId(Long id, Long electionId);

}
