import React, { useEffect, useState } from 'react'
import api from '../api/axios'
import BookCard from '../components/BookCard'

export default function MyBooks(){
  const [books,setBooks]=useState([])

  const fetch = async ()=>{
    const res = await api.get('/books/owner')
    setBooks(res.data.content || [])
  }
  useEffect(()=>{ fetch() },[])

  const toggle = async (id, type)=>{
    try{
      await api.patch(`/books/${type}/${id}`)
      fetch()
    }catch(e){ alert(e.response?.data || 'Action failed') }
  }

  return (
    <div>
      <h3>My Books</h3>
      {books.map(b=> (
        <BookCard key={b.id} book={b}>
          <div style={{display:'flex',flexDirection:'column',gap:8}}>
            <button className="btn secondary" onClick={()=>toggle(b.id,'shareable')}>{b.shareable? 'Unset Shareable':'Set Shareable'}</button>
            <button className="btn" onClick={()=>toggle(b.id,'archived')}>{b.archived? 'Unarchive':'Archive'}</button>
          </div>
        </BookCard>
      ))}
    </div>
  )
}
