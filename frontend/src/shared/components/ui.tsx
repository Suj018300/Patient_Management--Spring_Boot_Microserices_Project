import type { InputHTMLAttributes, ReactNode, TextareaHTMLAttributes } from 'react'
import type { RecordValue } from '../types'
import { formatValue } from '../utils'

export function Page({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-semibold">{title}</h1>
      {children}
    </section>
  )
}

export function Notice({ children, error = false }: { children: ReactNode; error?: boolean }) {
  return <p role={error ? 'alert' : 'status'} className={`rounded border p-3 ${error ? 'border-red-300 bg-red-50 text-red-800' : 'border-gray-300 bg-white'}`}>{children}</p>
}

export function Field({ label, ...props }: InputHTMLAttributes<HTMLInputElement> & { label: string }) {
  return (
    <label className="grid gap-1">
      <span className="font-medium">{label}</span>
      <input {...props} className="rounded border border-gray-300 bg-white px-3 py-2" />
    </label>
  )
}

export function TextAreaField({ label, ...props }: TextareaHTMLAttributes<HTMLTextAreaElement> & { label: string }) {
  return (
    <label className="grid gap-1">
      <span className="font-medium">{label}</span>
      <textarea {...props} className="rounded border border-gray-300 bg-white px-3 py-2" />
    </label>
  )
}

export function SubmitButton({ children, disabled }: { children: ReactNode; disabled?: boolean }) {
  return <button disabled={disabled} className="rounded bg-blue-700 px-4 py-2 text-white disabled:opacity-50">{children}</button>
}

export function DataTable({ rows, columns, empty = 'No records found.' }: { rows: RecordValue[]; columns: string[]; empty?: string }) {
  if (rows.length === 0) return <Notice>{empty}</Notice>
  return (
    <div className="overflow-x-auto rounded border bg-white">
      <table className="w-full border-collapse text-left">
        <thead><tr>{columns.map((column) => <th className="border-b p-3 capitalize" key={column}>{column.replace(/([A-Z])/g, ' $1')}</th>)}</tr></thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={String(row.id ?? row.branchId ?? row.doctorId ?? row.nurseId ?? row.medicineId ?? index)}>
              {columns.map((column) => <td className="border-b p-3" key={column}>{formatValue(row[column])}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
