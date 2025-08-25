package com.zameer.eVote.Repository;

import com.zameer.eVote.Model.ResultDto;
import com.zameer.eVote.Model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface VoteRepo extends JpaRepository<Vote, Long> {

    boolean existsByElectionIdAndVoterUsername(Long electionId, String voterUsername);

    void deleteByElectionId(Long electionId);

    @Query(value = "SELECT v.candidate_id, c.name, COUNT(*) " +
            "FROM vote v " +
            "JOIN candidate c ON v.candidate_id = c.id " +
            "WHERE v.election_id = :electionId " +
            "GROUP BY v.candidate_id, c.name", nativeQuery = true)
    List<Object[]> countByCandidateNative(@Param("electionId") Long electionId);
}

