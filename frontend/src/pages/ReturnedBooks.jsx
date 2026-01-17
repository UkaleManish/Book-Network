import React, { useEffect, useState } from 'react'
import api from '../api/axios'
import BookCard from '../components/BookCard'

export default function ReturnedBooks(){
  const [books,setBooks]=useState([])

  const fetch = async ()=>{
    const res = await api.get('/books/returned')
    setBooks(res.data.content || [])
  }
  useEffect(()=>{ fetch() },[])

  const approve = async (id)=>{
    try{
      await api.patch(`/books/borrow/return/approve/${id}`)
      fetch()
    }catch(e){ alert(e.response?.data || 'Approve failed') }
  }

  return (
    <div>
      <h3>Returned Books</h3>
      {books.map(b=> (
        <BookCard key={b.id} book={b}>
          <div>
            <button className="btn primary" onClick={()=>approve(b.id)} disabled={b.returnApproved}>{b.returnApproved? 'Approved':'Approve Return'}</button>
          </div>
        </BookCard>
      ))}
    </div>
  )
}
