import React, { useEffect, useState } from "react";
import api from "../api/axios";

export default function AdminPage({ user }) {
  const [elections, setElections] = useState([]);
  const [name, setName] = useState("");
  const [msg, setMsg] = useState(null);
  const [candidateName, setCandidateName] = useState("");
  const [candidateParty, setCandidateParty] = useState("");
  const [selectedElectionId, setSelectedElectionId] = useState(null);

  useEffect(() => {
    loadElections();
  }, []);

  async function loadElections() {
    try {
      const res = await api.get("/admin/elections");
      setElections(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error("Failed to load elections:", err);
      setMsg(err.response?.data || "Failed to load elections");
      setElections([]);
    }
  }

  async function createElection() {
    try {
      await api.post("/admin/elections", { name });
      setName("");
      loadElections();
    } catch (err) {
      setMsg(err.response?.data || "Failed to create election");
    }
  }

  async function start(id) {
    await api.post(`/admin/elections/${id}/start`);
    loadElections();
  }

  async function stop(id) {
    await api.post(`/admin/elections/${id}/stop`);
    loadElections();
  }

  async function restart(id) {
    await api.post(`/admin/elections/${id}/restart`);
    loadElections();
  }

  async function addCandidate() {
    if (!selectedElectionId) {
      setMsg("Select an election first");
      return;
    }
    try {
      await api.post(`/admin/elections/${selectedElectionId}/candidates`, {
        name: candidateName,
        party: candidateParty,
      });
      setCandidateName("");
      setCandidateParty("");
      setMsg("Candidate added successfully");
    } catch (err) {
      setMsg(err.response?.data || "Failed to add candidate");
    }
  }

  return (
    <div>
      <h2>Admin Panel</h2>
      {msg && <small style={{ color: "red" }}>{msg}</small>}

      <div style={{ marginTop: 12 }}>
        <input
          placeholder="Election name"
          value={name}
          onChange={(e) => setName(e.target.value)}
        />
        <button onClick={createElection}>Create Election</button>
      </div>

  
      <div style={{ marginTop: 20 }}>
        {elections.length === 0 ? (
          <p>No elections found</p>
        ) : (
          elections.map((e) => (
            <div className="card" key={e.id} style={{ padding: 10, marginBottom: 8 }}>
              <strong>{e.name}</strong> - {e.status}
              <div style={{ marginTop: 8 }}>
                <button onClick={() => start(e.id)}>Start</button>
                <button onClick={() => stop(e.id)}>Stop</button>
                <button onClick={() => restart(e.id)}>Restart</button>
                <button onClick={() => setSelectedElectionId(e.id)}>Add Candidate</button>
              </div>
            </div>
          ))
        )}
      </div>
      {selectedElectionId && (
        <div style={{ marginTop: 20 }}>
          <h4>Add Candidate</h4>
          <input
            placeholder="Candidate Name"
            value={candidateName}
            onChange={(e) => setCandidateName(e.target.value)}
          />
          <input
            placeholder="Party"
            value={candidateParty}
            onChange={(e) => setCandidateParty(e.target.value)}
          />
          <button onClick={addCandidate}>Add Candidate</button>
        </div>
      )}
    </div>
  );
}
