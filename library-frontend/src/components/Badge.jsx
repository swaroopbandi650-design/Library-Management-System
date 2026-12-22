export default function Badge({ available, total }) {
  const outOfStock = available === 0
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold
      ${outOfStock
        ? 'bg-red-100 text-red-700'
        : 'bg-green-100 text-green-700'
      }`}>
      {available} / {total}
    </span>
  )
}
