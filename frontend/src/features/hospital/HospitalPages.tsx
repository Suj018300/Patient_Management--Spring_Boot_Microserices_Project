import { useState, type FormEvent } from 'react'
import { api } from '../../api'
import { useRequest } from '../../shared/hooks/useRequest'
import type { Branch, RecordValue } from '../../shared/types'
import { DataTable, Field, Notice, Page, SubmitButton } from '../../shared/components/ui'
import { getError } from '../../shared/utils'

export function StaffPage({ kind }: { kind: 'doctors' | 'nurses' }) {
  const title = kind === 'doctors' ? 'Doctors' : 'Nurses'
  const { data: rows, error, loading, setData } = useRequest<RecordValue[]>(`/${kind}`)
  const { data: branches } = useRequest<Branch[]>('/branches')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    const payload: RecordValue = {
      branchId: data.get('branchId'),
      name: data.get('name'),
      email: data.get('email') || null,
      phone: data.get('phone') || null,
    }
    if (kind === 'doctors') payload.specialization = data.get('specialization')
    setBusy(true)
    setMessage('')
    try {
      const created = await api.post<RecordValue>(`/${kind}`, payload)
      setData([...(rows ?? []), created])
      form.reset()
    } catch (reason) {
      setMessage(getError(reason))
    } finally {
      setBusy(false)
    }
  }
  return (
    <Page title={title}>
      {error && <Notice error>{error}</Notice>}
      {loading ? <p>Loading {title.toLowerCase()}…</p> : <DataTable rows={rows ?? []} columns={kind === 'doctors' ? ['name', 'specialization', 'email', 'phone', 'branchName'] : ['name', 'email', 'phone', 'branchName']} />}
      <details className="rounded border bg-white p-4">
        <summary className="cursor-pointer font-medium">Add {kind === 'doctors' ? 'doctor' : 'nurse'}</summary>
        {message && <Notice error>{message}</Notice>}
        <form className="mt-4 grid max-w-xl gap-3" onSubmit={submit}>
          <label className="grid gap-1"><span className="font-medium">Branch</span><select name="branchId" className="rounded border p-2" required><option value="">Select a branch</option>{(branches ?? []).map((branch) => <option key={branch.branchId} value={branch.branchId}>{branch.branchName}</option>)}</select></label>
          <Field label="Name" name="name" required />
          {kind === 'doctors' && <Field label="Specialization" name="specialization" required />}
          <Field label="Email" name="email" type="email" />
          <Field label="Phone" name="phone" type="tel" />
          <SubmitButton disabled={busy}>{busy ? 'Saving…' : `Add ${kind === 'doctors' ? 'doctor' : 'nurse'}`}</SubmitButton>
        </form>
      </details>
    </Page>
  )
}

export function BranchesPage() {
  const { data: rows, error, loading, setData } = useRequest<RecordValue[]>('/branches')
  const { data: hospitals } = useRequest<RecordValue[]>('/hospitals')
  const [message, setMessage] = useState('')
  const [formError, setFormError] = useState('')
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    setFormError('')
    setMessage('')
    const created = await api.post<RecordValue>('/branches', {
      hospitalId: data.get('hospitalId'),
      branchName: data.get('branchName'),
      address: data.get('address'),
      city: data.get('city') || null,
      state: data.get('state') || null,
      country: data.get('country') || null,
      postalCode: data.get('postalCode') || null,
      phone: data.get('phone') || null,
    }).catch((reason: unknown) => { setFormError(getError(reason)); return null })
    if (created) {
      setData([...(rows ?? []), created])
      setMessage('Branch created.')
      form.reset()
    }
  }
  return (
    <Page title="Branches">
      {error && <Notice error>{error}</Notice>}
      {message && <Notice>{message}</Notice>}
      {formError && <Notice error>{formError}</Notice>}
      {loading ? <p>Loading branches…</p> : <DataTable rows={rows ?? []} columns={['branchName', 'address', 'city', 'state', 'country', 'phone']} />}
      <details className="rounded border bg-white p-4">
        <summary className="cursor-pointer font-medium">Add branch</summary>
        <form className="mt-4 grid max-w-xl gap-3" onSubmit={(event) => void submit(event)}>
          <label className="grid gap-1"><span className="font-medium">Hospital</span><select name="hospitalId" className="rounded border p-2" required><option value="">Select a hospital</option>{(hospitals ?? []).map((hospital) => <option key={String(hospital.hospitalId)} value={String(hospital.hospitalId)}>{String(hospital.name)}</option>)}</select></label>
          <Field label="Branch name" name="branchName" required />
          <Field label="Address" name="address" required />
          <Field label="City" name="city" />
          <Field label="State" name="state" />
          <Field label="Country" name="country" />
          <Field label="Postal code" name="postalCode" />
          <Field label="Phone" name="phone" />
          <SubmitButton>Add branch</SubmitButton>
        </form>
      </details>
    </Page>
  )
}

export function InviteCodePage() {
  const [code, setCode] = useState<{ code: string; expiresAt: string } | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const generate = async () => {
    setBusy(true)
    setError('')
    try {
      setCode(await api.post('/auth/v1/invite-code'))
    } catch (reason) {
      setError(getError(reason))
    } finally {
      setBusy(false)
    }
  }
  return <Page title="Invite Code">
    <p>Generate a staff invite code. Generating a new code deactivates the previous code.</p>
    <button className="rounded border bg-white px-4 py-2" onClick={() => void generate()} disabled={busy}>{busy ? 'Generating…' : 'Generate invite code'}</button>
    {error && <Notice error>{error}</Notice>}
    {code && <div className="rounded border bg-white p-4"><p className="font-medium">Current code</p><p className="my-2 font-mono text-xl">{code.code}</p><p>Expires: {new Date(code.expiresAt).toLocaleString()}</p></div>}
  </Page>
}
