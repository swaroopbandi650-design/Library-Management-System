import { useEffect, useState, useCallback } from 'react'
import { getActiveIssues, createIssue, returnBook } from '../api/issues'
import { getBooks } from '../api/books'
import { getMembers } from '../api/members'
import { useToast } from '../context/ToastContext'
import Spinner from '../components/Spinner'
import Modal from '../components/Modal'
import EmptyState from '../components/EmptyState'

export default function Issues() {
  const { toast } = useToast()
  const [issues,  setIssues]  = useState([])
  const [loading, setLoading] = useState(true)

  // Issue form state
  const [showForm,   setShowForm]  = useState(false)
  const [books,      setBooks]     = useState([])
  const [members,    setMembers]   = useState([])
  const [bookSearch, setBookSearch] = useState('')
  const [form,       setForm]      = useState({ bookId: '', memberId: '' })
  const [errors,     setErrors]    = useState({})
  const [issuing,    setIssuing]   = useState(false)
  const [successMsg, setSuccessMsg] = useState('')

  // Return state
  const [returning, setReturning] = useState(null)
  const [returnResult, setReturnResult] = useState(null)

  const loadIssues = useCallback(async () => {
    setLoading(true)
    try { const { data } = await getActiveIssues(); setIssues(data) }
    catch { toast('Failed to load active issues', 'error') }
    finally { setLoading(false) }
  }, [])

  useEffect(() => { loadIssues() }, [loadIssues])

  const openForm = async () => {
    setShowForm(true); setForm({ bookId: '', memberId: '' })
    setErrors({}); setSuccessMsg(''); setBookSearch('')
    const [b, m] = await Promise.all([getBooks(), getMembers()])
    setBooks(b.data); setMembers(m.data)
  }

  const availableBooks = books.filter((b) => {
    const matchSearch = b.title.toLowerCase().includes(bookSearch.toLowerCase()) ||
                        b.author.toLowerCase().includes(bookSearch.toLowerCase())
    return b.available > 0 && matchSearch
  })

  const validateIssue = () => {
    const e = {}
    if (!form.bookId)   e.bookId   = 'Select a book'
    if (!form.memberId) e.memberId = 'Select a member'
    return e
  }

  const handleIssue = async (e) => {
    e.preventDefault()
    const errs = validateIssue()
    if (Object.keys(errs).length) { setErrors(errs); return }
    setIssuing(true)
    try {
      const { data } = await createIssue({ bookId: Number(form.bookId), memberId: Number(form.memberId) })
      setSuccessMsg(`✅ Book issued! Due date: ${data.dueDate}`)
      toast('Book issued successfully', 'success')
      loadIssues()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to issue book', 'error')
    } finally { setIssuing(false) }
  }

  const handleReturn = async (issue) => {
    setReturning(issue.id)
    try {
      const { data } = await returnBook(issue.id)
      setReturnResult({ ...data, bookTitle: issue.bookTitle })
      loadIssues()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to return book', 'error')
    } finally { setReturning(null) }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <h1 className="text-2xl font-bold text-gray-900">Issues & Returns</h1>
        <button className="btn-primary" onClick={openForm}>+ Issue Book</button>
      </div>

      {/* Active issues table */}
      <div className="card p-0 overflow-hidden">
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="font-semibold text-gray-900">Active Issues</h2>
        </div>
        {loading ? <Spinner /> : issues.length === 0 ? (
          <EmptyState message="No active issues." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  <th className="table-th">Issue #</th>
                  <th className="table-th">Book</th>
                  <th className="table-th">Member</th>
                  <th className="table-th">Issued</th>
                  <th className="table-th">Due</th>
                  <th className="table-th">Status</th>
                  <th className="table-th">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {issues.map((i) => (
                  <tr key={i.id} className={`hover:bg-gray-50 ${i.overdue ? 'bg-red-50' : ''}`}>
                    <td className="table-td font-mono text-gray-400">#{i.id}</td>
                    <td className="table-td font-medium">{i.bookTitle}</td>
                    <td className="table-td">{i.memberName}</td>
                    <td className="table-td text-gray-500">{i.issueDate}</td>
                    <td className={`table-td font-medium ${i.overdue ? 'text-red-600' : 'text-gray-700'}`}>
                      {i.dueDate}
                    </td>
                    <td className="table-td">
                      {i.overdue
                        ? <span className="inline-flex px-2 py-0.5 rounded-full text-xs font-semibold bg-red-100 text-red-700">Overdue</span>
                        : <span className="inline-flex px-2 py-0.5 rounded-full text-xs font-semibold bg-green-100 text-green-700">Active</span>
                      }
                    </td>
                    <td className="table-td">
                      <button
                        onClick={() => handleReturn(i)}
                        disabled={returning === i.id}
                        className="text-sm font-medium text-blue-600 hover:text-blue-800 disabled:opacity-50"
                      >
                        {returning === i.id ? 'Returning…' : 'Return'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Issue Form Modal */}
      {showForm && (
        <Modal title="Issue a Book" onClose={() => setShowForm(false)}>
          {successMsg ? (
            <div className="text-center py-4 space-y-4">
              <p className="text-green-700 font-medium text-lg">{successMsg}</p>
              <div className="flex gap-3 justify-center">
                <button className="btn-secondary" onClick={() => setShowForm(false)}>Close</button>
                <button className="btn-primary" onClick={() => { setSuccessMsg(''); setForm({ bookId: '', memberId: '' }) }}>Issue Another</button>
              </div>
            </div>
          ) : (
            <form onSubmit={handleIssue} className="space-y-4" noValidate>
              {/* Book picker */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Book</label>
                <input className="input mb-2" placeholder="Search available books…"
                  value={bookSearch} onChange={(e) => setBookSearch(e.target.value)} />
                <select className={`input ${errors.bookId ? 'border-red-400' : ''}`} size={5}
                  value={form.bookId}
                  onChange={(e) => { setForm({ ...form, bookId: e.target.value }); setErrors({ ...errors, bookId: '' }) }}>
                  <option value="">— select a book —</option>
                  {availableBooks.map((b) => (
                    <option key={b.id} value={b.id}>{b.title} by {b.author} ({b.available} left)</option>
                  ))}
                </select>
                {errors.bookId && <p className="text-red-500 text-xs mt-1">{errors.bookId}</p>}
              </div>

              {/* Member picker */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Member</label>
                <select className={`input ${errors.memberId ? 'border-red-400' : ''}`}
                  value={form.memberId}
                  onChange={(e) => { setForm({ ...form, memberId: e.target.value }); setErrors({ ...errors, memberId: '' }) }}>
                  <option value="">— select a member —</option>
                  {members.map((m) => (
                    <option key={m.id} value={m.id}>{m.name} ({m.email})</option>
                  ))}
                </select>
                {errors.memberId && <p className="text-red-500 text-xs mt-1">{errors.memberId}</p>}
              </div>

              <div className="flex gap-3 justify-end pt-2">
                <button type="button" className="btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                <button type="submit" className="btn-primary" disabled={issuing}>
                  {issuing ? 'Issuing…' : 'Issue Book'}
                </button>
              </div>
            </form>
          )}
        </Modal>
      )}

      {/* Return Result Modal */}
      {returnResult && (
        <Modal title="Book Returned" onClose={() => setReturnResult(null)} size="sm">
          <div className="text-center space-y-3 py-2">
            <div className="text-4xl">{returnResult.fine > 0 ? '⚠️' : '✅'}</div>
            <p className="font-semibold text-gray-900">{returnResult.bookTitle}</p>
            <p className={`text-lg font-bold ${returnResult.fine > 0 ? 'text-red-600' : 'text-green-600'}`}>
              {returnResult.fine > 0
                ? `Fine: Rs. ${Number(returnResult.fine).toFixed(2)}`
                : 'Returned on time!'}
            </p>
            <p className="text-sm text-gray-500">{returnResult.message}</p>
            <button className="btn-primary w-full mt-2" onClick={() => setReturnResult(null)}>Done</button>
          </div>
        </Modal>
      )}
    </div>
  )
}
