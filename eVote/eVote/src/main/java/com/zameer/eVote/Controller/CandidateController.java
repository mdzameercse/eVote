package com.zameer.eVote.Controller;

import com.zameer.eVote.Model.Candidate;
import com.zameer.eVote.Model.CandidateDto;
import com.zameer.eVote.Model.Election;
import com.zameer.eVote.Repository.CandidateRepo;
import com.zameer.eVote.Repository.ElectionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/candidates")
@RequiredArgsConstructor
public class CandidateController {
    private final CandidateRepo candidateRepo;
    private final ElectionRepo electionRepo;


    @PostMapping("/add")
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        Election election = electionRepo.findById(candidate.getElection().getId())
                .orElseThrow(() -> new RuntimeException("Election not found"));
        candidate.setElection(election);
        return candidateRepo.save(candidate);
    }

    @GetMapping("/list")
    public List<Map<String, Object>> listCandidates(@RequestParam Long electionId) {
        return candidateRepo.findByElectionId(electionId)
                .stream()
                .map(c -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    m.put("party", null);
                    return m;
                })
                .collect(Collectors.toList());
    }

}
