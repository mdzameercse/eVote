import React, { useState } from 'react'
import api from '../api/axios'
import { useNavigate } from 'react-router-dom'

export default function RegisterPage(){
  const [username,setUsername] = useState('')
  const [password,setPassword] = useState('')
  const [err,setErr] = useState(null)
  const navigate = useNavigate()

  async function submit(e){
    e.preventDefault()
    setErr(null)
    try{
      await api.post('/auth/register', { username, password })
      navigate('/login')
    }catch(err){
      setErr(err.response?.data || 'Register failed')
    }
  }

  return (
    <div>
      <h2>Register</h2>
      <form onSubmit={submit}>
        <input value={username} onChange={e=>setUsername(e.target.value)} placeholder="Username" required />
        <input type="password" value={password} onChange={e=>setPassword(e.target.value)} placeholder="Password" required />
        <button type="submit">Register</button>
        {err && <small>{err}</small>}
      </form>
    </div>
  )
}
