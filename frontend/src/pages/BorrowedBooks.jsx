import React, { useEffect, useState } from 'react'
import api from '../api/axios'
import BookCard from '../components/BookCard'

export default function BorrowedBooks(){
  const [books,setBooks]=useState([])

  const fetch = async ()=>{
    const res = await api.get('/books/borrowed')
    setBooks(res.data.content || [])
  }
  useEffect(()=>{ fetch() },[])

  const handleReturn = async (id)=>{
    try{
      await api.patch(`/books/borrow/return/${id}`)
      fetch()
    }catch(e){ alert(e.response?.data || 'Return failed') }
  }

  return (
    <div>
      <h3>Borrowed Books</h3>
      {books.map(b=> (
        <BookCard key={b.id} book={b}>
          <div>
            <button className="btn" onClick={()=>handleReturn(b.id)} disabled={b.returned}>{b.returned? 'Returned':'Return'}</button>
          </div>
        </BookCard>
      ))}
    </div>
  )
}
