import React from 'react'
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import './index.css'
import Dashboard from '@/pages/Dashboard'
import Portfolios from '@/pages/Portfolios'
import Advisors from '@/pages/Advisors'
import Analytics from '@/pages/Analytics'
import Login from '@/pages/Login'
import Navbar from '@/components/Navbar'
import { useAuthStore } from '@/store/authStore'

function App() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated)

  return (
    <Router>
      <div className="min-h-screen bg-gray-50">
        {isAuthenticated && <Navbar />}
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route
            path="/dashboard"
            element={isAuthenticated ? <Dashboard /> : <Navigate to="/login" />}
          />
          <Route
            path="/portfolios"
            element={isAuthenticated ? <Portfolios /> : <Navigate to="/login" />}
          />
          <Route
            path="/advisors"
            element={isAuthenticated ? <Advisors /> : <Navigate to="/login" />}
          />
          <Route
            path="/analytics"
            element={isAuthenticated ? <Analytics /> : <Navigate to="/login" />}
          />
          <Route path="/" element={isAuthenticated ? <Navigate to="/dashboard" /> : <Navigate to="/login" />} />
        </Routes>
      </div>
    </Router>
  )
}

export default App
