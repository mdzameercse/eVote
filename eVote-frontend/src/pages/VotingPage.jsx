import React, { useEffect, useState } from "react";
import api from "../api/axios";

export default function VotingPage({ user }) {
  const [election, setElection] = useState(null);
  const [candidates, setCandidates] = useState([]);
  const [msg, setMsg] = useState(null);
  const [loading, setLoading] = useState(true);
  const [votedCandidateId, setVotedCandidateId] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const res = await api.get("/elections/active");
        if (!res.data?.id) {
          setElection(null);
          setCandidates([]);
          return;
        }
        setElection(res.data);

        const candRes = await api.get(`/candidates/list?electionId=${res.data.id}`);
        setCandidates(Array.isArray(candRes.data) ? candRes.data : []);

        if (user?.role !== "ADMIN") {
          const voteRes = await api.get(`/votes/check/${res.data.id}`);
          if (voteRes.data) setVotedCandidateId(voteRes.data ? voteRes.data : null);
        }

      } catch (err) {
        setMsg(err.response?.data || "Failed to load election");
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [user]);

  const vote = async (candidateId) => {
    if (!user || !election) return;
    try {
      await api.post("/votes", { electionId: election.id, candidateId });
      setMsg("Voted successfully");
      setVotedCandidateId(candidateId);
    } catch (err) {
      setMsg(err.response?.data || "Vote failed");
    }
  };

  if (loading) return <p>Loading election...</p>;
  if (!election) return <p>No active election</p>;

  return (
    <div>
      <h2>{election.name}</h2>
      {candidates.length === 0 ? (
        <p>No candidates available</p>
      ) : (
        candidates.map((c) => (
          <div key={c.id} className="card" style={{ marginBottom: 8 }}>
            <strong>{c.name}</strong>
            {c.party && <div>Party: {c.party}</div>}
            <button
              onClick={() => vote(c.id)}
              disabled={user.role === "ADMIN" || votedCandidateId !== null}
            >
              {user.role === "ADMIN"
                ? "Vote Disabled"
                : votedCandidateId === c.id
                ? "Voted"
                : "Vote"}
            </button>
          </div>
        ))
      )}
      {msg && (
        <small
          style={{
            color: votedCandidateId || user.role === "ADMIN" ? "green" : "red",
          }}
        >
          {msg}
        </small>
      )}
    </div>
  );
}
