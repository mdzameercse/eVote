import React, { useEffect, useState } from "react";
import api from "../api/axios";

export default function ResultsPage() {
  const [activeElectionId, setActiveElectionId] = useState(null);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const activeRes = await api.get("/elections/active");
        const electionId = activeRes.data.id;
        setActiveElectionId(electionId);

        const resultsRes = await api.get(`/results/${electionId}`);
        setResults(resultsRes.data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  if (loading) return <div>Loading election results...</div>;
  if (!activeElectionId) return <h2>No active election found.</h2>;
  if (!results.length) return <h2>No votes have been cast yet.</h2>;

  return (
    <div>
      <h2>Election Results</h2>
      {results.map((r) => (
        <div key={r.candidateId} className="card" style={{ margin: "10px", padding: "10px", border: "1px solid #ccc" }}>
          <strong>{r.candidateName}</strong>
          <div>Votes: {r.votes}</div>
        </div>
      ))}
    </div>
  );
}
