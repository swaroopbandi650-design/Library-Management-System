import { useEffect, useState, useCallback } from 'react'
import { getBooks, createBook, updateBook, deleteBook } from '../api/books'
import { useToast } from '../context/ToastContext'
import Spinner from '../components/Spinner'
import Modal from '../components/Modal'
import Badge from '../components/Badge'
import EmptyState from '../components/EmptyState'
import ConfirmDialog from '../components/ConfirmDialog'
import useDebounce from '../hooks/useDebounce'

const EMPTY_FORM = { title: '', author: '', quantity: '' }

function validate(form) {
  const e = {}
  if (!form.title.trim())  e.title  = 'Title is required'
  if (!form.author.trim()) e.author = 'Author is required'
  const q = Number(form.quantity)
  if (!form.quantity)      e.quantity = 'Quantity is required'
  else if (!Number.isInteger(q) || q < 1) e.quantity = 'Quantity must be ≥ 1'
  return e
}

export default function Books() {
  const { toast } = useToast()
  const [books,   setBooks]   = useState([])
  const [loading, setLoading] = useState(true)
  const [search,  setSearch]  = useState('')
  const debouncedSearch = useDebounce(search)

  const [modal,   setModal]   = useState(null)   // null | 'add' | 'edit'
  const [editing, setEditing] = useState(null)
  const [form,    setForm]    = useState(EMPTY_FORM)
  const [errors,  setErrors]  = useState({})
  const [saving,  setSaving]  = useState(false)

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting,     setDeleting]     = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const { data } = await getBooks(debouncedSearch)
      setBooks(data)
    } catch { toast('Failed to load books', 'error') }
    finally { setLoading(false) }
  }, [debouncedSearch])

  useEffect(() => { load() }, [load])

  const openAdd = () => {
    setEditing(null); setForm(EMPTY_FORM); setErrors({}); setModal('add')
  }
  const openEdit = (b) => {
    setEditing(b)
    setForm({ title: b.title, author: b.author, quantity: String(b.quantity) })
    setErrors({})
    setModal('edit')
  }
  const closeModal = () => setModal(null)

  const handleSave = async (e) => {
    e.preventDefault()
    const errs = validate(form)
    if (Object.keys(errs).length) { setErrors(errs); return }
    setSaving(true)
    try {
      const payload = { title: form.title.trim(), author: form.author.trim(), quantity: Number(form.quantity) }
      if (modal === 'add') {
        await createBook(payload)
        toast('Book added successfully', 'success')
      } else {
        await updateBook(editing.id, payload)
        toast('Book updated successfully', 'success')
      }
      closeModal(); load()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to save book', 'error')
    } finally { setSaving(false) }
  }

  const handleDelete = async () => {
    setDeleting(true)
    try {
      await deleteBook(deleteTarget.id)
      toast('Book deleted', 'success')
      setDeleteTarget(null); load()
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to delete book', 'error')
      setDeleteTarget(null)
    } finally { setDeleting(false) }
  }

  const field = (key, label, type = 'text', extra = {}) => (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
      <input
        type={type}
        className={`input ${errors[key] ? 'border-red-400' : ''}`}
        value={form[key]}
        onChange={(e) => { setForm({ ...form, [key]: e.target.value }); setErrors({ ...errors, [key]: '' }) }}
        {...extra}
      />
      {errors[key] && <p className="text-red-500 text-xs mt-1">{errors[key]}</p>}
    </div>
  )

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <h1 className="text-2xl font-bold text-gray-900">Books</h1>
        <button className="btn-primary" onClick={openAdd}>+ Add Book</button>
      </div>

      {/* Search */}
      <div className="relative max-w-sm">
        <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">🔍</span>
        <input
          className="input pl-9"
          placeholder="Search by title or author…"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {/* Table */}
      {loading ? <Spinner /> : books.length === 0 ? (
        <EmptyState message={search ? 'No books match your search.' : 'No books yet. Add one!'} />
      ) : (
        <div className="card p-0 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  <th className="table-th">ID</th>
                  <th className="table-th">Title</th>
                  <th className="table-th">Author</th>
                  <th className="table-th">Availability</th>
                  <th className="table-th">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {books.map((b) => (
                  <tr key={b.id} className="hover:bg-gray-50">
                    <td className="table-td font-mono text-gray-400">#{b.id}</td>
                    <td className="table-td font-medium text-gray-900">{b.title}</td>
                    <td className="table-td text-gray-600">{b.author}</td>
                    <td className="table-td"><Badge available={b.available} total={b.quantity} /></td>
                    <td className="table-td">
                      <div className="flex gap-2">
                        <button onClick={() => openEdit(b)}
                          className="text-blue-600 hover:text-blue-800 text-sm font-medium">Edit</button>
                        <button onClick={() => setDeleteTarget(b)}
                          className="text-red-500 hover:text-red-700 text-sm font-medium">Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="px-6 py-3 border-t border-gray-100 text-sm text-gray-400">
            {books.length} book{books.length !== 1 ? 's' : ''} found
          </div>
        </div>
      )}

      {/* Add / Edit Modal */}
      {modal && (
        <Modal title={modal === 'add' ? 'Add Book' : 'Edit Book'} onClose={closeModal}>
          <form onSubmit={handleSave} className="space-y-4" noValidate>
            {field('title',    'Title',    'text',   { placeholder: 'e.g. Clean Code', autoFocus: true })}
            {field('author',   'Author',   'text',   { placeholder: 'e.g. Robert Martin' })}
            {field('quantity', 'Quantity', 'number', { placeholder: '1', min: 1 })}
            <div className="flex gap-3 justify-end pt-2">
              <button type="button" className="btn-secondary" onClick={closeModal}>Cancel</button>
              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Saving…' : modal === 'add' ? 'Add Book' : 'Save Changes'}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Delete Confirm */}
      {deleteTarget && (
        <ConfirmDialog
          message={`Delete "${deleteTarget.title}"? This cannot be undone.`}
          onConfirm={handleDelete}
          onCancel={() => setDeleteTarget(null)}
          loading={deleting}
        />
      )}
    </div>
  )
}
