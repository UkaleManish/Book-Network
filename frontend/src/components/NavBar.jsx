import React from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { getToken, logout, getUsernameFromToken } from '../auth/auth'

export default function NavBar(){
  const nav = useNavigate()
  const token = getToken()
  const username = getUsernameFromToken()

  const handleLogout = ()=>{
    logout()
    nav('/login')
  }

  return (
    <div className="nav">
      <NavLink to="/books">All Books</NavLink>
      {token && <NavLink to="/my-books">My Books</NavLink>}
      {token && <NavLink to="/borrowed">Borrowed</NavLink>}
      {token && <NavLink to="/returned">Returned</NavLink>}
      {token && <NavLink to="/add">Add Book</NavLink>}
      <div style={{marginLeft:'auto'}}>
        {!token && <NavLink to="/login">Login</NavLink>}
        {!token && <NavLink to="/register">Register</NavLink>}
        {token && <span className="muted" style={{marginRight:12}}>{username}</span>}
        {token && <button className="btn" onClick={handleLogout}>Logout</button>}
      </div>
    </div>
  )
}
