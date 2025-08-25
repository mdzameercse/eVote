import React, { useEffect, useState } from 'react'
import { Routes, Route, Link, useNavigate, Navigate } from 'react-router-dom'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import VotingPage from './pages/VotingPage'
import AdminPage from './pages/AdminPage'
import ResultsPage from './pages/ResultsPage'
import { getMeFromToken, logout } from './api/auth'

export default function App() {
  const [user, setUser] = useState(null)
  const navigate = useNavigate()

  useEffect(() => {
    const u = getMeFromToken()
    setUser(u)
  }, [])

  function handleLogout() {
    logout()
    setUser(null)
    navigate('/login')
  }

  return (
    <div className="container">
      <header>
        <h1>eVote</h1>
        <nav>
          {!user && <Link to="/login">Login</Link>}
          {!user && <Link to="/register">Register</Link>}

          {user && <Link to="/">Vote</Link>}

          {user && user.role === 'ADMIN' && <Link to="/results/9">Results</Link>}

          {user?.role === 'ADMIN' && <Link to="/admin">Admin</Link>}

          {user && <button className="linklike" onClick={handleLogout}>Logout</button>}
        </nav>
      </header>

      <main>
        <Routes>
          <Route path="/login" element={<LoginPage onLogin={(u) => setUser(u)} />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route path="/" element={<VotingPage user={user} />} />
          {user?.role === 'ADMIN' && <Route path="/admin" element={<AdminPage user={user} />} />}
          {user?.role === 'ADMIN' && <Route path="/results/:id" element={<ResultsPage />} />}
          <Route path="*" element={<Navigate to={user ? '/' : '/login'} />} />
        </Routes>
      </main>
    </div>
  )
}
