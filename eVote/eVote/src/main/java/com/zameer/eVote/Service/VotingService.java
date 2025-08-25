package com.zameer.eVote.Service;

import com.zameer.eVote.Model.*;
import com.zameer.eVote.Repository.CandidateRepo;
import com.zameer.eVote.Repository.ElectionRepo;
import com.zameer.eVote.Repository.VoteRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VotingService {

    private final VoteRepo voteRepo;
    private final ElectionRepo electionRepo;
    private final CandidateRepo candidateRepo;

    @Transactional
    public void castVote(String voterUsername, Long electionId, Long candidateId) {
        Election e = electionRepo.findById(electionId).orElseThrow();
        if (e.getStatus() != ElectionStatus.ACTIVE) {
            throw new IllegalStateException("Election not active");
        }
        if (voteRepo.existsByElectionIdAndVoterUsername(electionId, voterUsername)) {
            throw new IllegalStateException("Already voted");
        }
        Candidate c = candidateRepo.findByIdAndElectionId(candidateId, electionId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid candidate"));
        Vote v = new Vote();
        v.setElection(e);
        v.setVoterUsername(voterUsername);
        v.setCandidate(c);
        voteRepo.save(v);
    }

    public List<ResultDto> results(Long electionId) {
        List<Object[]> rows = voteRepo.countByCandidateNative(electionId);
        return rows.stream()
                .map(r -> new ResultDto(
                        ((Number) r[0]).longValue(),
                        (String) r[1],
                        ((Number) r[2]).longValue()
                ))
                .collect(Collectors.toList());
    }

    public boolean hasVoted(String username, Long electionId) {
        return voteRepo.existsByElectionIdAndVoterUsername(electionId, username);
    }
}
