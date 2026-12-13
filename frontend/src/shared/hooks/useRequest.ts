import { useEffect, useState } from 'react'
import { api } from '../../api'
import { getError } from '../utils'

export function useRequest<T>(path: string) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    if (!path) {
      setData(null)
      setError('')
      setLoading(false)
      return () => { active = false }
    }
    setLoading(true)
    setError('')
    api.get<T>(path)
      .then((result) => { if (active) setData(result) })
      .catch((reason: unknown) => { if (active) setError(getError(reason)) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [path])

  return { data, error, loading, setData }
}
