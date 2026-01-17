import React from 'react'

export default function BookCard({book, children}){
  return (
    <div className="card">
      <div className="row">
        <div className="col">
          <strong>{book.title}</strong>
          <div className="muted">{book.authorName} • {book.isbn}</div>
          <div style={{marginTop:8}}>{book.synopsis}</div>
        </div>
        <div style={{width:200}}>
          <div className="muted">Owner: {book.owner}</div>
          <div style={{marginTop:12}}>{children}</div>
        </div>
      </div>
    </div>
  )
}
