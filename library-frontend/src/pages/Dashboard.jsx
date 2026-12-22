import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getStats } from '../api/stats'
import { getActiveIssues } from '../api/issues'
import Spinner from '../components/Spinner'
import { useToast } from '../context/ToastContext'

const StatCard = ({ label, value, icon, color, to }) => (
  <Link to={to} className={`card flex items-center gap-4 hover:shadow-md transition-shadow`}>
    <div className={`w-14 h-14 rounded-xl flex items-center justify-center text-2xl ${color}`}>
      {icon}
    </div>
    <div>
      <p className="text-2xl font-bold text-gray-900">{value ?? '—'}</p>
      <p className="text-sm text-gray-500">{label}</p>
    </div>
  </Link>
)

export default function Dashboard() {
  const { toast } = useToast()
  const [stats, setStats]   = useState(null)
  const [issues, setIssues] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([getStats(), getActiveIssues()])
      .then(([s, i]) => {
        setStats(s.data)
        // show only the 5 most recent (API returns ordered by due_date asc, reverse for recent)
        setIssues([...i.data].slice(0, 5))
      })
      .catch(() => toast('Failed to load dashboard data', 'error'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>

      {/* Stat cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-5 gap-4">
        <StatCard label="Total Books"      value={stats?.totalBooks}     icon="📚" color="bg-blue-100"   to="/books" />
        <StatCard label="Available Copies" value={stats?.availableBooks} icon="✅" color="bg-green-100"  to="/books" />
        <StatCard label="Members"          value={stats?.totalMembers}   icon="👥" color="bg-purple-100" to="/members" />
        <StatCard label="Active Issues"    value={stats?.activeIssues}   icon="🔄" color="bg-yellow-100" to="/issues" />
        <StatCard label="Overdue"          value={stats?.overdueIssues}  icon="⏰"
          color={stats?.overdueIssues > 0 ? 'bg-red-100' : 'bg-gray-100'}
          to="/overdue"
        />
      </div>

      {/* Recent issues table */}
      <div className="card p-0 overflow-hidden">
        <div className="px-6 py-4 border-b border-gray-100 flex items-center justify-between">
          <h2 className="font-semibold text-gray-900">Recent Active Issues</h2>
          <Link to="/issues" className="text-sm text-blue-600 hover:underline">View all →</Link>
        </div>

        {issues.length === 0 ? (
          <p className="text-center text-gray-400 py-10 text-sm">No active issues right now.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="table-th">Issue #</th>
                  <th className="table-th">Book</th>
                  <th className="table-th">Member</th>
                  <th className="table-th">Issued</th>
                  <th className="table-th">Due</th>
                  <th className="table-th">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {issues.map((i) => (
                  <tr key={i.id} className={`hover:bg-gray-50 ${i.overdue ? 'bg-red-50' : ''}`}>
                    <td className="table-td font-mono">#{i.id}</td>
                    <td className="table-td font-medium">{i.bookTitle}</td>
                    <td className="table-td">{i.memberName}</td>
                    <td className="table-td text-gray-500">{i.issueDate}</td>
                    <td className="table-td text-gray-500">{i.dueDate}</td>
                    <td className="table-td">
                      {i.overdue
                        ? <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-red-100 text-red-700">Overdue</span>
                        : <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-green-100 text-green-700">Active</span>
                      }
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
