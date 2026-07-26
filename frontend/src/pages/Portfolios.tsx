import React, { useState } from 'react'

const Portfolios: React.FC = () => {
  const [portfolios] = useState([
    { id: 1, name: 'Balanced Growth Portfolio', value: 500000, allocation: '60/30/10', lastRebalance: '2024-06-15' },
    { id: 2, name: 'Conservative Income', value: 350000, allocation: '30/60/10', lastRebalance: '2024-07-01' },
    { id: 3, name: 'Aggressive Growth', value: 1200000, allocation: '80/15/5', lastRebalance: '2024-06-20' },
  ])

  return (
    <div className="container">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold text-gray-800">Portfolios</h1>
        <button className="btn btn-primary">New Portfolio</button>
      </div>

      <div className="card">
        <div className="table-responsive">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Name</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Value</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Allocation</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Last Rebalance</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Actions</th>
              </tr>
            </thead>
            <tbody>
              {portfolios.map((portfolio) => (
                <tr key={portfolio.id} className="border-b hover:bg-gray-50">
                  <td className="py-3 px-4">{portfolio.name}</td>
                  <td className="py-3 px-4 font-semibold">${(portfolio.value / 1000).toFixed(0)}K</td>
                  <td className="py-3 px-4">{portfolio.allocation}</td>
                  <td className="py-3 px-4">{portfolio.lastRebalance}</td>
                  <td className="py-3 px-4">
                    <button className="text-blue-600 hover:text-blue-800 mr-4">View</button>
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

export default Portfolios
