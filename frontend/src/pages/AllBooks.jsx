import React, { useEffect, useState } from 'react'
import api from '../api/axios'
import BookCard from '../components/BookCard'

export default function AllBooks(){
  const [books,setBooks]=useState([])
  const [borrowed,setBorrowed]=useState(new Set())

  const fetch = async ()=>{
    const res = await api.get('/books')
    setBooks(res.data.content || [])
    // fetch borrowed to mark disabled
    const br = await api.get('/books/borrowed')
    const setIds = new Set((br.data.content||[]).map(b=>b.id))
    setBorrowed(setIds)
  }

  useEffect(()=>{ fetch() },[])

  const handleBorrow = async (id)=>{
    try{
      await api.post(`/books/borrow/${id}`)
      // mark as borrowed
      setBorrowed(prev=>new Set(prev).add(id))
    }catch(e){ alert(e.response?.data || 'Borrow failed') }
  }

  return (
    <div>
      <h3>All Books</h3>
      {books.map(b=> (
        <BookCard key={b.id} book={b}>
          <div>
            <button className={`btn primary ${borrowed.has(b.id)?'disabled':''}`} disabled={borrowed.has(b.id)} onClick={()=>handleBorrow(b.id)}>Borrow</button>
          </div>
        </BookCard>
      ))}
    </div>
  )
}
