import { createContext, useContext, useState, useCallback } from 'react'

const ToastContext = createContext(null)

let idCounter = 0

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])

  const toast = useCallback((message, type = 'info') => {
    const id = ++idCounter
    setToasts((prev) => [...prev, { id, message, type }])
    setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== id)), 4000)
  }, [])

  const remove = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id))
  }, [])

  return (
    <ToastContext.Provider value={{ toast }}>
      {children}
      {/* Toast container */}
      <div className="fixed top-4 right-4 z-50 flex flex-col gap-2 w-80">
        {toasts.map((t) => (
          <div
            key={t.id}
            className={`flex items-start gap-3 p-4 rounded-lg shadow-lg text-sm font-medium animate-fade-in
              ${t.type === 'success' ? 'bg-green-600 text-white' : ''}
              ${t.type === 'error'   ? 'bg-red-600 text-white'   : ''}
              ${t.type === 'info'    ? 'bg-blue-600 text-white'  : ''}
              ${t.type === 'warn'    ? 'bg-yellow-500 text-white': ''}
            `}
          >
            <span className="flex-1">{t.message}</span>
            <button onClick={() => remove(t.id)} className="ml-2 text-white/80 hover:text-white">✕</button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  )
}

export const useToast = () => useContext(ToastContext)
