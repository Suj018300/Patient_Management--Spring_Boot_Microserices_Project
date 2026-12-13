import { useMemo } from 'react'
import { useRequest } from '../../shared/hooks/useRequest'
import type { RecordValue } from '../../shared/types'
import { Notice, Page } from '../../shared/components/ui'
import { formatValue } from '../../shared/utils'

export function NotificationsPage() {
  const { data, error, loading } = useRequest<RecordValue[]>('/notifications')
  const notifications = useMemo(() => [...(data ?? [])].sort((a, b) => Date.parse(String(b.createdAt ?? '')) - Date.parse(String(a.createdAt ?? ''))), [data])
  return <Page title="Notifications">
    {error && <Notice error>{error}</Notice>}
    {loading ? <p>Loading notifications…</p> : notifications.length === 0 ? <Notice>No notifications.</Notice> : (
      <ol className="space-y-3">{notifications.map((item, index) => <li key={`${String(item.relatedEntityId ?? index)}-${String(item.createdAt ?? '')}`} className="rounded border bg-white p-4"><p className="font-medium">{String(item.type ?? 'Notification')}</p><p>{String(item.message ?? '')}</p><time className="mt-2 block text-sm text-gray-600">{formatValue(item.createdAt)}</time></li>)}</ol>
    )}
  </Page>
}
