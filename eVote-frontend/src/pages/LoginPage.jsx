import React, { useState } from "react";
import api from "../api/axios";
import { saveToken, getMeFromToken } from "../api/auth";
import { useNavigate } from "react-router-dom";

export default function LoginPage({ onLogin }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [err, setErr] = useState(null);
  const navigate = useNavigate();

  async function submit(e) {
    e.preventDefault();
    setErr(null);

    try {
      
      const res = await api.post("/auth/login", { username, password });

      
      const { token, role } = res.data;

      
      saveToken(token);

      
      const me = getMeFromToken();
      me.role = role; 
      onLogin && onLogin(me);

    
      if (role === "ADMIN") {
        navigate("/admin");
      } else {
        navigate("/");
      }
    } catch (error) {
      setErr(error.response?.data || "Login failed");
    }
  }

  return (
    <div className="login-container">
      <h2>Login</h2>
      <form onSubmit={submit}>
        <input
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="Username"
          required
        />
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Password"
          required
        />
        <button type="submit">Login</button>
        {err && <small style={{ color: "red" }}>{err}</small>}
      </form>
    </div>
  );
}
