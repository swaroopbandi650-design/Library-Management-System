import { useEffect, useState, useCallback } from 'react'
import { getMembers, createMember, updateMember, deleteMember, getMemberIssues } from '../api/members'
import { useToast } from '../context/ToastContext'
import Spinner from '../components/Spinner'
import Modal from '../components/Modal'
import EmptyState from '../components/EmptyState'
import ConfirmDialog from '../components/ConfirmDialog'

const EMPTY_FORM = { name: '', email: '', phone: '' }

function validate(form) {
  const e = {}
  if (!form.name.trim()) e.name = 'Name is required'
  if (!form.email.trim()) e.email = 'Email is required'
  else if (!/^[\w.+\-]+@[\w\-]+\.[a-zA-Z]{2,}$/.test(form.email)) e.email = 'Invalid email address'
  if (!form.phone.trim()) e.phone = 'Phone is required'
  else if (!/^\d{10}$/.test(form.phone.trim())) e.phone = 'Phone must be exactly 10 digits'
  return e
}

export default function Members() {
  const { toast } = useToast()
  const [members, setMembers] = useState([])
  const [loading, setLoading] = useState(true)
  const [search,  setSearch]  = useState('')

  const [modal,   setModal]   = useState(null)
  const [editing, setEditing] = useState(null)
  const [form,    setForm]    = useState(EMPTY_FORM)
  const [errors,  setErrors]  = useState({})
  const [saving,  setSaving]  = useState(false)

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting,     setDeleting]     = useState(false)

  // History drawer
  const [drawerMember, setDrawerMember] = useState(null)
  const [history,      setHistory]      = useState([])
  const [histLoading,  setHistLoading]  = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try { const { data } = await getMembers(); setMembers(data) }
    catch { toast('Failed to load members', 'error') }
    finally { setLoading(false) }
  }, [])

  useEffect(() => { load() }, [load])

  const filtered = members.filter((m) => {
    const q = search.toLowerCase()
    return m.name.toLowerCase().includes(q) ||
           m.email.toLowerCase().includes(q) ||
           m.phone.includes(q)
  })

  const openAdd  = () => { setEditing(null); setForm(EMPTY_FORM); setErrors({}); setModal('add') }
  const openEdit = (m) => {
    setEditing(m); setForm({ name: m.name, email: m.email, phone: m.phone }); setErrors({}); setModal('edit')
  }

  const handleSave = async (e) => {
    e.preventDefault()
    const errs = validate(form)
    if (Object.keys(errs).length) { setErrors(errs); return }
    setSaving(true)
    try {
      const payload = { name: form.name.trim(), email: form.email.trim().toLowerCase(), phone: form.phone.trim() }
      if (modal === 'add') { await createMember(payload); toast('Member added', 'success') }
      else { await updateMember(editing.id, payload); toast('Member updated', 'success') }
      setModal(null); load()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to save member', 'error')
    } finally { setSaving(false) }
  }

  const handleDelete = async () => {
    setDeleting(true)
    try {
      await deleteMember(deleteTarget.id)
      toast('Member deleted', 'success')
      setDeleteTarget(null); load()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to delete member', 'error')
      setDeleteTarget(null)
    } finally { setDeleting(false) }
  }

  const openHistory = async (m) => {
    setDrawerMember(m); setHistory([]); setHistLoading(true)
    try { const { data } = await getMemberIssues(m.id); setHistory(data) }
    catch { toast('Failed to load history', 'error') }
    finally { setHistLoading(false) }
  }

  const field = (key, label, type = 'text', extra = {}) => (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
      <input type={type} className={`input ${errors[key] ? 'border-red-400' : ''}`}
        value={form[key]}
        onChange={(e) => { setForm({ ...form, [key]: e.target.value }); setErrors({ ...errors, [key]: '' }) }}
        {...extra} />
      {errors[key] && <p className="text-red-500 text-xs mt-1">{errors[key]}</p>}
    </div>
  )

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <h1 className="text-2xl font-bold text-gray-900">Members</h1>
        <button className="btn-primary" onClick={openAdd}>+ Add Member</button>
      </div>

      <div className="relative max-w-sm">
        <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">🔍</span>
        <input className="input pl-9" placeholder="Search by name, email or phone…"
          value={search} onChange={(e) => setSearch(e.target.value)} />
      </div>

      {loading ? <Spinner /> : filtered.length === 0 ? (
        <EmptyState message={search ? 'No members match your search.' : 'No members yet.'} />
      ) : (
        <div className="card p-0 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  <th className="table-th">ID</th>
                  <th className="table-th">Name</th>
                  <th className="table-th">Email</th>
                  <th className="table-th">Phone</th>
                  <th className="table-th">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.map((m) => (
                  <tr key={m.id} className="hover:bg-gray-50">
                    <td className="table-td font-mono text-gray-400">#{m.id}</td>
                    <td className="table-td font-medium">{m.name}</td>
                    <td className="table-td text-gray-600">{m.email}</td>
                    <td className="table-td text-gray-600">{m.phone}</td>
                    <td className="table-td">
                      <div className="flex gap-2 flex-wrap">
                        <button onClick={() => openHistory(m)} className="text-purple-600 hover:text-purple-800 text-sm font-medium">History</button>
                        <button onClick={() => openEdit(m)}    className="text-blue-600 hover:text-blue-800 text-sm font-medium">Edit</button>
                        <button onClick={() => setDeleteTarget(m)} className="text-red-500 hover:text-red-700 text-sm font-medium">Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="px-6 py-3 border-t border-gray-100 text-sm text-gray-400">
            {filtered.length} member{filtered.length !== 1 ? 's' : ''}
          </div>
        </div>
      )}

      {/* Add/Edit Modal */}
      {modal && (
        <Modal title={modal === 'add' ? 'Add Member' : 'Edit Member'} onClose={() => setModal(null)}>
          <form onSubmit={handleSave} className="space-y-4" noValidate>
            {field('name',  'Full Name', 'text',  { placeholder: 'e.g. Swaroop', autoFocus: true })}
            {field('email', 'Email',     'email', { placeholder: 'e.g. swaroop@gmail.com' })}
            {field('phone', 'Phone',     'tel',   { placeholder: '10-digit number' })}
            <div className="flex gap-3 justify-end pt-2">
              <button type="button" className="btn-secondary" onClick={() => setModal(null)}>Cancel</button>
              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Saving…' : modal === 'add' ? 'Add Member' : 'Save Changes'}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Delete Confirm */}
      {deleteTarget && (
        <ConfirmDialog
          message={`Delete member "${deleteTarget.name}"? This cannot be undone.`}
          onConfirm={handleDelete} onCancel={() => setDeleteTarget(null)} loading={deleting}
        />
      )}

      {/* History Drawer */}
      {drawerMember && (
        <div className="fixed inset-0 z-40 flex justify-end">
          <div className="absolute inset-0 bg-black/40" onClick={() => setDrawerMember(null)} />
          <div className="relative bg-white w-full max-w-lg h-full shadow-2xl flex flex-col z-50">
            <div className="flex items-center justify-between px-6 py-4 border-b">
              <div>
                <h2 className="font-semibold text-gray-900">Issue History</h2>
                <p className="text-sm text-gray-500">{drawerMember.name}</p>
              </div>
              <button onClick={() => setDrawerMember(null)} className="text-gray-400 hover:text-gray-600 text-xl">✕</button>
            </div>
            <div className="flex-1 overflow-y-auto p-6">
              {histLoading ? <Spinner /> : history.length === 0 ? (
                <EmptyState message="No issue history for this member." />
              ) : (
                <div className="space-y-3">
                  {history.map((h) => (
                    <div key={h.id} className={`p-4 rounded-xl border ${h.returned ? 'border-gray-200 bg-gray-50' : h.overdue ? 'border-red-200 bg-red-50' : 'border-blue-200 bg-blue-50'}`}>
                      <div className="flex items-start justify-between gap-2">
                        <p className="font-medium text-gray-900 text-sm">{h.bookTitle}</p>
                        <span className={`text-xs font-semibold px-2 py-0.5 rounded-full ${
                          h.returned ? 'bg-gray-200 text-gray-600'
                          : h.overdue  ? 'bg-red-200 text-red-700'
                          : 'bg-blue-200 text-blue-700'}`}>
                          {h.returned ? 'Returned' : h.overdue ? 'Overdue' : 'Active'}
                        </span>
                      </div>
                      <div className="text-xs text-gray-500 mt-1 space-y-0.5">
                        <p>Issued: {h.issueDate} · Due: {h.dueDate}</p>
                        {h.returnDate && <p>Returned: {h.returnDate}</p>}
                        {h.fine > 0 && <p className="text-red-600 font-medium">Fine: Rs. {Number(h.fine).toFixed(2)}</p>}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
