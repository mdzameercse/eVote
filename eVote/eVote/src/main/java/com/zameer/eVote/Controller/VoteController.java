package com.zameer.eVote.Controller;

import com.zameer.eVote.Model.ResultDto;
import com.zameer.eVote.Service.ElectionService;
import com.zameer.eVote.Service.VotingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
@RestController
@CrossOrigin
@RequiredArgsConstructor
public class VoteController {

    private final VotingService votingService;
    private final ElectionService electionService;

    @GetMapping("/elections/active")
    public ResponseEntity<?> activeElections() {
        var e = electionService.active();
        if (e == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No active elections");
        }
        return ResponseEntity.ok(e);
    }

    public record VoteReq(Long electionId, Long candidateId) {}

    @PostMapping("/votes")
    @PreAuthorize("hasRole('VOTER')")
    public ResponseEntity<?> vote(@RequestBody VoteReq req, Principal principal) {
        try {
            votingService.castVote(principal.getName(), req.electionId(), req.candidateId());
            return ResponseEntity.ok("Voted successfully");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/results/{electionId}")
    public List<ResultDto> results(@PathVariable Long electionId) {
        return votingService.results(electionId);
    }

    @GetMapping("/votes/check/{electionId}")
    public ResponseEntity<Boolean> hasVoted(@PathVariable Long electionId, Principal principal) {
        boolean voted = votingService.hasVoted(principal.getName(), electionId);
        return ResponseEntity.ok(voted);
    }
}
