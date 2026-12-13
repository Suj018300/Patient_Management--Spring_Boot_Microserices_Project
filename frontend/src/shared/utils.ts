import type { ReactNode } from 'react'
import { ApiError } from '../api'

export function getError(error: unknown) {
  return error instanceof ApiError ? error.message : error instanceof Error ? error.message : 'Something went wrong'
}

export function formatValue(value: unknown): ReactNode {
  if (value === null || value === undefined || value === '') return '—'
  if (typeof value === 'object') return JSON.stringify(value)
  if (typeof value === 'string' && !Number.isNaN(Date.parse(value)) && value.includes('T')) return new Date(value).toLocaleString()
  return String(value)
}
