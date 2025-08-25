package com.zameer.eVote.Repository;

import com.zameer.eVote.Model.Election;
import com.zameer.eVote.Model.ElectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface ElectionRepo extends JpaRepository<Election, Long> {
    Optional<Election> findFirstByStatus(ElectionStatus status);
}
