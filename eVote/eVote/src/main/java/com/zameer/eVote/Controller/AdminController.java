package com.zameer.eVote.Controller;

import com.zameer.eVote.Model.Candidate;
import com.zameer.eVote.Model.Election;
import com.zameer.eVote.Repository.CandidateRepo;
import com.zameer.eVote.Repository.ElectionRepo;
import com.zameer.eVote.Service.ElectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@CrossOrigin
public class AdminController {
    private final ElectionService service;
    private final CandidateRepo candidateRepo;
    private final ElectionRepo electionRepo;
    @PostMapping("/elections")
    public Election createElection(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        Election election = new Election();
        election.setName(name);
        return service.create(election);
    }

    @PostMapping("/elections/{id}/start")
    public void startElection(@PathVariable Long id) {
        service.start(id);
    }

    @PostMapping("/elections/{id}/stop")
    public void stopElection(@PathVariable Long id) {
        service.stop(id);
    }

    @PostMapping("/elections/{id}/restart")
    public void restartElection(@PathVariable Long id) {
        service.restart(id);
    }

    @GetMapping("/elections/{id}/candidates")
    public List<Candidate> getCandidates(@PathVariable Long id) {
        return service.candidates(id);
    }

    @GetMapping("/elections")
    public List<Election> getAllElections() {
        return service.getAll();
    }
    @PostMapping("/elections/{electionId}/candidates")
    public Candidate addCandidate(@PathVariable Long electionId, @RequestBody Candidate candidate) {
        Election election =electionRepo.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        candidate.setElection(election); // attach to the election
        return candidateRepo.save(candidate);
    }

}
