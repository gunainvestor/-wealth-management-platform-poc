import React from 'react'
import { Link, useLocation } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

const Navbar: React.FC = () => {
  const location = useLocation()
  const { logout } = useAuthStore()

  const isActive = (path: string) => location.pathname === path

  return (
    <nav className="bg-white shadow-md">
      <div className="container flex justify-between items-center py-4">
        <Link to="/dashboard" className="text-2xl font-bold text-blue-600">
          Wealth Mgmt
        </Link>
        <div className="flex gap-6 items-center">
          <Link
            to="/dashboard"
            className={`font-semibold ${isActive('/dashboard') ? 'text-blue-600' : 'text-gray-600 hover:text-blue-600'}`}
          >
            Dashboard
          </Link>
          <Link
            to="/portfolios"
            className={`font-semibold ${isActive('/portfolios') ? 'text-blue-600' : 'text-gray-600 hover:text-blue-600'}`}
          >
            Portfolios
          </Link>
          <Link
            to="/advisors"
            className={`font-semibold ${isActive('/advisors') ? 'text-blue-600' : 'text-gray-600 hover:text-blue-600'}`}
          >
            Advisors
          </Link>
          <Link
            to="/analytics"
            className={`font-semibold ${isActive('/analytics') ? 'text-blue-600' : 'text-gray-600 hover:text-blue-600'}`}
          >
            Analytics
          </Link>
          <button
            onClick={logout}
            className="btn btn-secondary"
          >
            Logout
          </button>
        </div>
      </div>
    </nav>
  )
}

export default Navbar
