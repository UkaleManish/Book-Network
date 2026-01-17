import React, { useState } from 'react'
import api from '../api/axios'
import { saveToken, getToken } from '../auth/auth'
import { useNavigate } from 'react-router-dom'

export default function Login(){
  const [email,setEmail]=useState('')
  const [password,setPassword]=useState('')
  const [error,setError]=useState(null)
  const nav = useNavigate()

  if (getToken()){
    nav('/books')
  }

  const submit = async (e)=>{
    e.preventDefault()
    try{
      const res = await api.post('/auth/authenticate', { email, password })
      saveToken(res.data.token)
      nav('/books')
    }catch(e){
      setError(e.response?.data || 'Login failed')
    }
  }

  return (
    <div className="card">
      <h3>Login</h3>
      <form className="form" onSubmit={submit}>
        <input value={email} onChange={e=>setEmail(e.target.value)} placeholder="email" />
        <input type="password" value={password} onChange={e=>setPassword(e.target.value)} placeholder="password" />
        <button className="btn primary">Login</button>
        {error && <div className="muted">{JSON.stringify(error)}</div>}
      </form>
    </div>
  )
}
