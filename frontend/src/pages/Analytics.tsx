import React, { useState } from 'react'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts'

const Analytics: React.FC = () => {
  const [data] = useState([
    { date: '2024-01', return: 2.1, benchmark: 1.8 },
    { date: '2024-02', return: 1.9, benchmark: 2.1 },
    { date: '2024-03', return: 3.2, benchmark: 2.8 },
    { date: '2024-04', return: 2.1, benchmark: 1.5 },
    { date: '2024-05', return: 4.5, benchmark: 3.9 },
    { date: '2024-06', return: 3.8, benchmark: 3.2 },
  ])

  const [segments] = useState([
    { name: 'High Net Worth', minAUM: 1000000, clientCount: 25, avgReturn: 4.2 },
    { name: 'Mass Affluent', minAUM: 250000, clientCount: 120, avgReturn: 3.5 },
    { name: 'Emerging', minAUM: 100000, clientCount: 200, avgReturn: 3.1 },
  ])

  return (
    <div className="container">
      <h1 className="text-4xl font-bold text-gray-800 mb-8">Analytics</h1>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4 mb-8">
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Avg Return (YTD)</h3>
          <p className="text-3xl font-bold text-green-600 mt-2">3.43%</p>
          <p className="text-blue-600 text-sm mt-1">vs 2.88% benchmark</p>
        </div>
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Volatility</h3>
          <p className="text-3xl font-bold text-orange-600 mt-2">12.5%</p>
          <p className="text-gray-600 text-sm mt-1">Standard deviation</p>
        </div>
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Sharpe Ratio</h3>
          <p className="text-3xl font-bold text-blue-600 mt-2">0.98</p>
          <p className="text-gray-600 text-sm mt-1">Risk-adjusted performance</p>
        </div>
      </div>

      <div className="card mb-8">
        <h2 className="text-xl font-bold text-gray-800 mb-4">Portfolio Performance vs Benchmark</h2>
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="date" />
            <YAxis />
            <Tooltip />
            <Legend />
            <Line type="monotone" dataKey="return" stroke="#8884d8" name="Portfolio Return" />
            <Line type="monotone" dataKey="benchmark" stroke="#82ca9d" name="S&P 500 Benchmark" />
          </LineChart>
        </ResponsiveContainer>
      </div>

      <div className="card">
        <h2 className="text-xl font-bold text-gray-800 mb-4">Client Segments</h2>
        <div className="table-responsive">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Segment</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Min AUM</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Clients</th>
                <th className="text-left py-3 px-4 font-semibold text-gray-700">Avg Return</th>
              </tr>
            </thead>
            <tbody>
              {segments.map((segment, idx) => (
                <tr key={idx} className="border-b hover:bg-gray-50">
                  <td className="py-3 px-4 font-semibold">{segment.name}</td>
                  <td className="py-3 px-4">${(segment.minAUM / 1000000).toFixed(1)}M+</td>
                  <td className="py-3 px-4">{segment.clientCount}</td>
                  <td className="py-3 px-4 text-green-600 font-semibold">{segment.avgReturn}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default Analytics
