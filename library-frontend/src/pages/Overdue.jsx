import { useEffect, useState } from 'react'
import { getOverdueIssues } from '../api/issues'
import { useToast } from '../context/ToastContext'
import Spinner from '../components/Spinner'
import EmptyState from '../components/EmptyState'

export default function Overdue() {
  const { toast }   = useToast()
  const [rows, setRows]     = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getOverdueIssues()
      .then(({ data }) => setRows(data))
      .catch(() => toast('Failed to load overdue issues', 'error'))
      .finally(() => setLoading(false))
  }, [])

  const totalFine = rows.reduce((sum, r) => sum + Number(r.fine || 0), 0)

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Overdue Books</h1>
        {rows.length > 0 && (
          <span className="bg-red-100 text-red-700 text-sm font-semibold px-4 py-2 rounded-full">
            {rows.length} overdue · Total fine: Rs. {totalFine.toFixed(2)}
          </span>
        )}
      </div>

      {loading ? <Spinner /> : rows.length === 0 ? (
        <div className="card text-center py-16">
          <div className="text-5xl mb-4">🎉</div>
          <p className="text-lg font-semibold text-gray-900">All clear!</p>
          <p className="text-gray-500 text-sm mt-1">No overdue books right now.</p>
        </div>
      ) : (
        <div className="card p-0 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-red-50 border-b border-red-100">
                <tr>
                  <th className="table-th text-red-700">Issue #</th>
                  <th className="table-th text-red-700">Book</th>
                  <th className="table-th text-red-700">Member</th>
                  <th className="table-th text-red-700">Due Date</th>
                  <th className="table-th text-red-700">Days Late</th>
                  <th className="table-th text-red-700">Accrued Fine</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-red-100">
                {rows.map((r) => (
                  <tr key={r.id} className="bg-red-50 hover:bg-red-100 transition-colors">
                    <td className="table-td font-mono text-red-400">#{r.id}</td>
                    <td className="table-td font-medium text-gray-900">{r.bookTitle}</td>
                    <td className="table-td text-gray-700">
                      <div>{r.memberName}</div>
                      {r.memberPhone && <div className="text-xs text-gray-400">{r.memberPhone}</div>}
                    </td>
                    <td className="table-td font-medium text-red-600">{r.dueDate}</td>
                    <td className="table-td">
                      <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold bg-red-200 text-red-800">
                        {r.daysLate ?? '-'} day{r.daysLate !== 1 ? 's' : ''}
                      </span>
                    </td>
                    <td className="table-td font-bold text-red-700">
                      Rs. {Number(r.fine || 0).toFixed(2)}
                    </td>
                  </tr>
                ))}
              </tbody>
              <tfoot className="bg-red-100 border-t border-red-200">
                <tr>
                  <td colSpan={5} className="table-td font-semibold text-right text-red-700">
                    Total Accrued Fine:
                  </td>
                  <td className="table-td font-bold text-red-800 text-lg">
                    Rs. {totalFine.toFixed(2)}
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
