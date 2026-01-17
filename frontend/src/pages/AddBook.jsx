import React, { useState } from 'react'
import api from '../api/axios'
import { useNavigate } from 'react-router-dom'

export default function AddBook(){
  const [title,setTitle]=useState('')
  const [author,setAuthor]=useState('')
  const [isbn,setIsbn]=useState('')
  const [synopsis,setSynopsis]=useState('')
  const [shareable,setShareable]=useState(false)
  const nav = useNavigate()

  const submit = async (e)=>{
    e.preventDefault()
    try{
      await api.post('/books', { title, authorName: author, isbn, synopsis, shareable })
      nav('/my-books')
    }catch(e){ alert(e.response?.data || 'Add failed') }
  }

  return (
    <div className="card">
      <h3>Add Book</h3>
      <form className="form" onSubmit={submit}>
        <input value={title} onChange={e=>setTitle(e.target.value)} placeholder="Title" required />
        <input value={author} onChange={e=>setAuthor(e.target.value)} placeholder="Author" required />
        <input value={isbn} onChange={e=>setIsbn(e.target.value)} placeholder="ISBN" required />
        <textarea value={synopsis} onChange={e=>setSynopsis(e.target.value)} placeholder="Synopsis" />
        <label><input type="checkbox" checked={shareable} onChange={e=>setShareable(e.target.checked)} /> Shareable</label>
        <button className="btn primary">Add</button>
      </form>
    </div>
  )
}
