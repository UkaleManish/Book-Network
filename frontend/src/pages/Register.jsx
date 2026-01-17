import React, { useState } from 'react'
import api from '../api/axios'
import { useNavigate } from 'react-router-dom'

export default function Register(){
  const [email,setEmail]=useState('')
  const [password,setPassword]=useState('')
  const [firstname,setFirstname]=useState('')
  const [lastname,setLastname]=useState('')
  const [message,setMessage]=useState(null)
  const nav = useNavigate()

  const submit = async (e)=>{
    e.preventDefault()
    try{
      await api.post('/auth/register', { firstname, lastname, email, password })
      setMessage('Registration submitted. Check your email to activate account.')
      setTimeout(()=>nav('/login'),2000)
    }catch(e){
      setMessage('Registration failed: ' + e.response?.data)
    }
  }

  return (
    <div className="card">
      <h3>Register</h3>
      <form className="form" onSubmit={submit}>
        <input value={firstname} onChange={e=>setFirstname(e.target.value)} placeholder="First name" required />
        <input value={lastname} onChange={e=>setLastname(e.target.value)} placeholder="Last name" required />
        <input value={email} onChange={e=>setEmail(e.target.value)} placeholder="email" required />
        <input type="password" value={password} onChange={e=>setPassword(e.target.value)} placeholder="password" required />
        <button className="btn primary">Register</button>
        {message && <div className="muted">{message}</div>}
      </form>
    </div>
  )
}
