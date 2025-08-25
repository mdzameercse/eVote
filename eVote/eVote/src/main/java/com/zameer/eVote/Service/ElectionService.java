package com.zameer.eVote.Service;

import com.zameer.eVote.Model.Candidate;
import com.zameer.eVote.Model.Election;
import com.zameer.eVote.Model.ElectionStatus;
import com.zameer.eVote.Repository.CandidateRepo;
import com.zameer.eVote.Repository.ElectionRepo;
import com.zameer.eVote.Repository.VoteRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ElectionService {
    private final ElectionRepo electionRepo;
    private final CandidateRepo candidateRepo;
    private final VoteRepo voteRepo;
    public Election create(Election e) {
        e.setStatus(ElectionStatus.DRAFT); return electionRepo.save(e); }
    public List<Election> all() { return electionRepo.findAll(); }

    public Election active() { return electionRepo.findFirstByStatus(ElectionStatus.ACTIVE).orElse(null); }

    @Transactional
    public void start(Long id) {
        Election e = electionRepo.findById(id).orElseThrow();
        e.setStatus(ElectionStatus.ACTIVE);
        e.setStartedAt(Instant.now());
    }

    @Transactional
    public void stop(Long id) {
        Election e = electionRepo.findById(id).orElseThrow();
        e.setStatus(ElectionStatus.CLOSED);
        e.setEndedAt(Instant.now());
    }

    @Transactional
    public void restart(Long id) {
        Election e = electionRepo.findById(id).orElseThrow();
        // Clear votes for a fresh round
        voteRepo.deleteByElectionId(id);
        e.setStatus(ElectionStatus.ACTIVE);
        e.setStartedAt(Instant.now());
        e.setEndedAt(null);
    }

    public List<Candidate> candidates(Long electionId) {
        return candidateRepo.findByElectionId(electionId);
    }

    public List<Election> getAll() {
       return electionRepo.findAll();
    }
    public Candidate addCandidate(Long electionId, String name) {
        Election election = electionRepo.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));

        Candidate candidate = new Candidate();
        candidate.setName(name);
        candidate.setElection(election);

        return candidateRepo.save(candidate);
    }
}
