import React, { useState } from 'react'

const Advisors: React.FC = () => {
  const [advisors] = useState([
    { id: 1, name: 'John Smith', email: 'john@wealth.com', aum: 15000000, clients: 45, status: 'ACTIVE' },
    { id: 2, name: 'Sarah Johnson', email: 'sarah@wealth.com', aum: 22000000, clients: 62, status: 'ACTIVE' },
    { id: 3, name: 'Michael Brown', email: 'michael@wealth.com', aum: 18500000, clients: 52, status: 'ACTIVE' },
  ])

  return (
    <div className="container">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold text-gray-800">Advisors</h1>
        <button className="btn btn-primary">Add Advisor</button>
      </div>

      <div className="card">
        <div className="table-responsive">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Name</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Email</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">AUM</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Clients</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Status</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Actions</th>
              </tr>
            </thead>
            <tbody>
              {advisors.map((advisor) => (
                <tr key={advisor.id} className="border-b hover:bg-gray-50">
                  <td className="py-3 px-4 font-semibold">{advisor.name}</td>
                  <td className="py-3 px-4">{advisor.email}</td>
                  <td className="py-3 px-4">${(advisor.aum / 1000000).toFixed(1)}M</td>
                  <td className="py-3 px-4">{advisor.clients}</td>
                  <td className="py-3 px-4">
                    <span className="bg-green-100 text-green-800 px-3 py-1 rounded-full text-sm">
                      {advisor.status}
                    </span>
                  </td>
                  <td className="py-3 px-4">
                    <button className="text-blue-600 hover:text-blue-800 mr-4">Profile</button>
                    <button className="text-gray-600 hover:text-gray-800">Edit</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default Advisors
