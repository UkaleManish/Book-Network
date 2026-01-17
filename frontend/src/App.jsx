import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import NavBar from './components/NavBar'
import Login from './pages/Login'
import Register from './pages/Register'
import AllBooks from './pages/AllBooks'
import MyBooks from './pages/MyBooks'
import BorrowedBooks from './pages/BorrowedBooks'
import ReturnedBooks from './pages/ReturnedBooks'
import AddBook from './pages/AddBook'
import ProtectedRoute from './components/ProtectedRoute'

export default function App(){
  return (
    <div>
      <NavBar />
      <div className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/books" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route element={<ProtectedRoute />}>
            <Route path="/books" element={<AllBooks />} />
            <Route path="/my-books" element={<MyBooks />} />
            <Route path="/borrowed" element={<BorrowedBooks />} />
            <Route path="/returned" element={<ReturnedBooks />} />
            <Route path="/add" element={<AddBook />} />
          </Route>
        </Routes>
      </div>
    </div>
  )
}
