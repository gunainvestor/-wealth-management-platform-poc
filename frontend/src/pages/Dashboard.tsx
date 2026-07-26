import React, { useEffect, useState } from 'react'
import { PieChart, Pie, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts'

const Dashboard: React.FC = () => {
  const [portfolioData] = useState([
    { name: 'AAPL', value: 35, price: 182.50 },
    { name: 'MSFT', value: 25, price: 415.30 },
    { name: 'GOOGL', value: 20, price: 140.80 },
    { name: 'AMZN', value: 20, price: 178.90 },
  ])

  const [performanceData] = useState([
    { month: 'Jan', return: 2.5 },
    { month: 'Feb', return: 1.8 },
    { month: 'Mar', return: 3.2 },
    { month: 'Apr', return: 2.1 },
    { month: 'May', return: 4.5 },
    { month: 'Jun', return: 3.8 },
  ])

  return (
    <div className="container">
      <h1 className="text-4xl font-bold text-gray-800 mb-8">Dashboard</h1>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Total Portfolio Value</h3>
          <p className="text-3xl font-bold text-blue-600 mt-2">$2,450,000</p>
          <p className="text-green-600 text-sm mt-1">+2.15% this month</p>
        </div>
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Total Gain/Loss</h3>
          <p className="text-3xl font-bold text-green-600 mt-2">+$245,000</p>
          <p className="text-gray-600 text-sm mt-1">10.06% return</p>
        </div>
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Active Portfolios</h3>
          <p className="text-3xl font-bold text-blue-600 mt-2">12</p>
          <p className="text-gray-600 text-sm mt-1">All balanced</p>
        </div>
        <div className="card">
          <h3 className="text-gray-600 text-sm font-semibold">Annual Advisory Fee</h3>
          <p className="text-3xl font-bold text-orange-600 mt-2">$12,250</p>
          <p className="text-gray-600 text-sm mt-1">0.50% average</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div className="card">
          <h2 className="text-xl font-bold text-gray-800 mb-4">Portfolio Allocation</h2>
          <ResponsiveContainer width="100%" height={300}>
            <PieChart>
              <Pie
                data={portfolioData}
                cx="50%"
                cy="50%"
                labelLine={false}
                label={({ name, value }) => `${name}: ${value}%`}
                outerRadius={80}
                fill="#8884d8"
                dataKey="value"
              />
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h2 className="text-xl font-bold text-gray-800 mb-4">Monthly Performance</h2>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={performanceData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="month" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Bar dataKey="return" fill="#8884d8" name="Return %" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card mt-8">
        <h2 className="text-xl font-bold text-gray-800 mb-4">Recent Alerts</h2>
        <div className="space-y-3">
          <div className="flex justify-between items-center p-3 bg-yellow-50 rounded border-l-4 border-yellow-400">
            <div>
              <p className="font-semibold">Portfolio Drift Detected</p>
              <p className="text-sm text-gray-600">AAPL position drifted 8% above target</p>
            </div>
            <span className="bg-yellow-200 text-yellow-800 px-3 py-1 rounded-full text-sm">MEDIUM</span>
          </div>
          <div className="flex justify-between items-center p-3 bg-blue-50 rounded border-l-4 border-blue-400">
            <div>
              <p className="font-semibold">Rebalancing Opportunity</p>
              <p className="text-sm text-gray-600">Your portfolio is eligible for tax-loss harvesting</p>
            </div>
            <span className="bg-blue-200 text-blue-800 px-3 py-1 rounded-full text-sm">INFO</span>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Dashboard
