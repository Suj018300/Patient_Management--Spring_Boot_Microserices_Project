import { useEffect, useMemo, useState, type FormEvent, type InputHTMLAttributes, type ReactNode, type TextareaHTMLAttributes } from 'react'
import { Link, NavLink, Navigate, Outlet, Route, Routes, useLocation, useNavigate, useParams } from 'react-router-dom'
import { api, ApiError } from './api'
import { decodeTokenRoles, defaultAppPath, useAuth } from './auth'

type RecordValue = Record<string, unknown>
type Branch = { branchId: string; branchName: string; hospitalId?: string }
type Patient = {
  id: string
  name: string
  email: string
  address: string
  dateOfBirth: string
  branchId: string
  branchName: string
  doctorId: string
  nurseId: string
  admittedAt?: string
  dischargedAt?: string
}

function getError(error: unknown) {
  return error instanceof ApiError ? error.message : error instanceof Error ? error.message : 'Something went wrong'
}

function useRequest<T>(path: string) {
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

function Page({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-semibold">{title}</h1>
      {children}
    </section>
  )
}

function Notice({ children, error = false }: { children: ReactNode; error?: boolean }) {
  return <p role={error ? 'alert' : 'status'} className={`rounded border p-3 ${error ? 'border-red-300 bg-red-50 text-red-800' : 'border-gray-300 bg-white'}`}>{children}</p>
}

function Field({ label, ...props }: InputHTMLAttributes<HTMLInputElement> & { label: string }) {
  return (
    <label className="grid gap-1">
      <span className="font-medium">{label}</span>
      <input {...props} className="rounded border border-gray-300 bg-white px-3 py-2" />
    </label>
  )
}

function TextAreaField({ label, ...props }: TextareaHTMLAttributes<HTMLTextAreaElement> & { label: string }) {
  return (
    <label className="grid gap-1">
      <span className="font-medium">{label}</span>
      <textarea {...props} className="rounded border border-gray-300 bg-white px-3 py-2" />
    </label>
  )
}

function SubmitButton({ children, disabled }: { children: ReactNode; disabled?: boolean }) {
  return <button disabled={disabled} className="rounded bg-blue-700 px-4 py-2 text-white disabled:opacity-50">{children}</button>
}

function AccessRoute({ children }: { children?: ReactNode }) {
  const { accessToken, roles } = useAuth()
  if (!accessToken) return <Navigate to="/login" replace />
  if (roles.length === 0) return <Navigate to="/get-started" replace />
  return children ? <>{children}</> : <Outlet />
}

function AdminRoute({ children }: { children?: ReactNode }) {
  const { roles } = useAuth()
  if (!roles.includes('ADMIN')) return <Navigate to="/patients" replace />
  return children ? <>{children}</> : <Outlet />
}

function PublicOnlyRoute() {
  const { accessToken, roles } = useAuth()
  if (accessToken) return <Navigate to={defaultAppPath(roles)} replace />
  return <Outlet />
}

function HomeRoute() {
  const { accessToken, roles } = useAuth()
  if (!accessToken) return <Navigate to="/login" replace />
  return <Navigate to={defaultAppPath(roles)} replace />
}

function AuthLayout({ title, children }: { title: string; children: ReactNode }) {
  return (
    <main className="mx-auto mt-12 w-full max-w-lg space-y-4 rounded border bg-white p-6">
      <h1 className="text-2xl font-semibold">{title}</h1>
      {children}
    </main>
  )
}

function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      const newRoles = await login(String(data.get('email')), String(data.get('password')))
      navigate(defaultAppPath(newRoles), { replace: true })
    } catch (reason) {
      setError(getError(reason))
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthLayout title="Sign in">
      {error && <Notice error>{error}</Notice>}
      <form className="space-y-4" onSubmit={submit}>
        <Field label="Email" name="email" type="email" required autoComplete="email" />
        <Field label="Password" name="password" type="password" required autoComplete="current-password" />
        <SubmitButton disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</SubmitButton>
      </form>
      <p>Need an account? <Link className="text-blue-700 underline" to="/register">Register</Link></p>
    </AuthLayout>
  )
}

function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      await register(String(data.get('name')), String(data.get('email')), String(data.get('password')))
      navigate('/get-started', { replace: true })
    } catch (reason) {
      setError(getError(reason))
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthLayout title="Create an account">
      {error && <Notice error>{error}</Notice>}
      <form className="space-y-4" onSubmit={submit}>
        <Field label="Name" name="name" required autoComplete="name" />
        <Field label="Email" name="email" type="email" required autoComplete="email" />
        <Field label="Password" name="password" type="password" required minLength={8} autoComplete="new-password" />
        <SubmitButton disabled={busy}>{busy ? 'Creating account…' : 'Register'}</SubmitButton>
      </form>
      <p>Already registered? <Link className="text-blue-700 underline" to="/login">Sign in</Link></p>
    </AuthLayout>
  )
}

function GetStartedPage() {
  const { accessToken, roles, refreshAccessToken } = useAuth()
  const navigate = useNavigate()
  const [choice, setChoice] = useState<'create' | 'join' | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      if (choice === 'create') {
        await api.post('/auth/v1/create-hospital', {
          name: String(data.get('name')),
          address: String(data.get('address')),
        })
      } else {
        await api.post('/auth/v1/join-with-code', { code: String(data.get('code')) })
      }
      const token = await refreshAccessToken()
      const updatedRoles = decodeTokenRoles(token)
      if (updatedRoles.length === 0) throw new Error('The account role was not updated. Please try again.')
      navigate(defaultAppPath(updatedRoles), { replace: true })
    } catch (reason) {
      setError(getError(reason))
    } finally {
      setBusy(false)
    }
  }

  if (!accessToken) return <Navigate to="/login" replace />
  if (roles.length > 0) return <Navigate to={defaultAppPath(roles)} replace />

  return (
    <main className="mx-auto mt-12 w-full max-w-2xl space-y-6 p-6">
      <h1 className="text-2xl font-semibold">Get Started</h1>
      {!choice ? (
        <div className="grid gap-4 sm:grid-cols-2">
          <button onClick={() => setChoice('create')} className="rounded border bg-white p-8 text-left text-lg font-medium">Create Hospital</button>
          <button onClick={() => setChoice('join')} className="rounded border bg-white p-8 text-left text-lg font-medium">Join as Staff</button>
        </div>
      ) : (
        <section className="rounded border bg-white p-6">
          <h2 className="mb-4 text-xl font-medium">{choice === 'create' ? 'Create Hospital' : 'Join as Staff'}</h2>
          {error && <Notice error>{error}</Notice>}
          <form onSubmit={submit} className="mt-4 space-y-4">
            {choice === 'create' ? (
              <>
                <Field label="Hospital name" name="name" required />
                <TextAreaField label="Address" name="address" required rows={3} />
              </>
            ) : <Field label="Invite code" name="code" required />}
            <div className="flex gap-3">
              <SubmitButton disabled={busy}>{busy ? 'Submitting…' : choice === 'create' ? 'Create Hospital' : 'Join as Staff'}</SubmitButton>
              <button type="button" className="rounded border px-4 py-2" onClick={() => { setChoice(null); setError('') }}>Back</button>
            </div>
          </form>
        </section>
      )}
    </main>
  )
}

const links = [
  { to: '/hospital/doctors', label: 'Doctors', section: 'Hospital', roles: ['ADMIN', 'STAFF'] },
  { to: '/hospital/nurses', label: 'Nurses', section: 'Hospital', roles: ['ADMIN', 'STAFF'] },
  { to: '/hospital/branches', label: 'Branches', section: 'Hospital', roles: ['ADMIN'] },
  { to: '/hospital/invite-code', label: 'Invite Code', section: 'Hospital', roles: ['ADMIN'] },
  { to: '/patients', label: 'Patients', section: 'Main', roles: ['ADMIN', 'STAFF'] },
  { to: '/notifications', label: 'Notifications', section: 'Main', roles: ['ADMIN', 'STAFF'] },
  { to: '/analytics', label: 'Analytics', section: 'Main', roles: ['ADMIN'] },
]

function AppShell() {
  const { roles, userName, logout } = useAuth()
  const visibleLinks = links.filter((link) => link.roles.some((role) => roles.includes(role)))
  const hospitalLinks = visibleLinks.filter((link) => link.section === 'Hospital')
  const mainLinks = visibleLinks.filter((link) => link.section === 'Main')
  return (
    <div className="min-h-screen md:flex">
      <aside className="w-full border-b bg-white p-4 md:min-h-screen md:w-60 md:border-b-0 md:border-r">
        <Link to="/" className="mb-4 block text-lg font-semibold">Hospital Management</Link>
        <p className="mb-4 text-sm text-gray-600">{userName || roles.join(', ')}</p>
        <p className="mb-1 text-sm font-semibold">Hospital</p>
        <nav className="mb-4 flex flex-wrap gap-2 md:flex-col">
          {hospitalLinks.map(({ to, label }) => <NavLink key={to} to={to} className={({ isActive }) => `rounded px-3 py-2 ${isActive ? 'bg-gray-200 font-medium' : 'hover:bg-gray-100'}`}>{label}</NavLink>)}
        </nav>
        <nav className="flex flex-wrap gap-2 md:flex-col">
          {mainLinks.map(({ to, label }) => <NavLink key={to} to={to} className={({ isActive }) => `rounded px-3 py-2 ${isActive ? 'bg-gray-200 font-medium' : 'hover:bg-gray-100'}`}>{label}</NavLink>)}
        </nav>
        <button onClick={() => void logout()} className="mt-4 rounded border px-3 py-2">Sign out</button>
      </aside>
      <main className="min-w-0 flex-1 p-4 md:p-8"><Outlet /></main>
    </div>
  )
}

function DataTable({ rows, columns, empty = 'No records found.' }: { rows: RecordValue[]; columns: string[]; empty?: string }) {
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

function formatValue(value: unknown): ReactNode {
  if (value === null || value === undefined || value === '') return '—'
  if (typeof value === 'object') return JSON.stringify(value)
  if (typeof value === 'string' && !Number.isNaN(Date.parse(value)) && value.includes('T')) return new Date(value).toLocaleString()
  return String(value)
}

function StaffPage({ kind }: { kind: 'doctors' | 'nurses' }) {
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

function BranchesPage() {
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

function InviteCodePage() {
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

function PatientsPage() {
  const { data: patients, error, loading } = useRequest<Patient[]>('/api/patients')
  return <Page title="Patients">
    <Link to="/patients/new" className="inline-block rounded bg-blue-700 px-4 py-2 text-white">Register patient</Link>
    {error && <Notice error>{error}</Notice>}
    {loading ? <p>Loading patients…</p> : (patients ?? []).length === 0 ? <Notice>No patients found.</Notice> : (
      <div className="overflow-x-auto rounded border bg-white">
        <table className="w-full border-collapse text-left">
          <thead><tr>{['Name', 'Email', 'Branch', 'Admitted', 'Details'].map((column) => <th className="border-b p-3" key={column}>{column}</th>)}</tr></thead>
          <tbody>{(patients ?? []).map((patient) => <tr key={patient.id} className="border-b"><td className="p-3">{patient.name}</td><td className="p-3">{patient.email}</td><td className="p-3">{patient.branchName}</td><td className="p-3">{formatValue(patient.admittedAt)}</td><td className="p-3"><Link className="text-blue-700 underline" to={`/patients/${patient.id}`}>Open</Link></td></tr>)}</tbody>
        </table>
      </div>
    )}
  </Page>
}

function PatientRegistrationPage() {
  const navigate = useNavigate()
  const { data: branches } = useRequest<Branch[]>('/api/patients/form-data/branches')
  const [branchId, setBranchId] = useState('')
  const { data: doctors } = useRequest<RecordValue[]>(branchId ? `/api/patients/form-data/branches/${branchId}/doctors` : '')
  const { data: nurses } = useRequest<RecordValue[]>(branchId ? `/api/patients/form-data/branches/${branchId}/nurses` : '')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const selectedBranch = (branches ?? []).find((branch) => branch.branchId === branchId)
    setBusy(true)
    setError('')
    try {
      const patient = await api.post<Patient>('/api/patients', {
        name: data.get('name'),
        email: data.get('email'),
        address: data.get('address'),
        dateOfBirth: data.get('dateOfBirth'),
        branchId,
        branchName: selectedBranch?.branchName ?? '',
        doctorId: data.get('doctorId'),
        nurseId: data.get('nurseId'),
      })
      navigate(`/patients/${patient.id}`)
    } catch (reason) {
      setError(getError(reason))
    } finally {
      setBusy(false)
    }
  }
  return <Page title="Register patient">
    {error && <Notice error>{error}</Notice>}
    <form className="grid max-w-xl gap-3 rounded border bg-white p-4" onSubmit={submit}>
      <Field label="Name" name="name" required />
      <Field label="Email" name="email" type="email" required />
      <TextAreaField label="Address" name="address" required rows={2} />
      <Field label="Date of birth" name="dateOfBirth" type="date" required />
      <label className="grid gap-1"><span className="font-medium">Branch</span><select name="branchId" value={branchId} onChange={(event) => setBranchId(event.target.value)} className="rounded border p-2" required><option value="">Select a branch</option>{(branches ?? []).map((branch) => <option key={branch.branchId} value={branch.branchId}>{branch.branchName}</option>)}</select></label>
      <label className="grid gap-1"><span className="font-medium">Doctor</span><select name="doctorId" className="rounded border p-2" required><option value="">Select a doctor</option>{(doctors ?? []).map((doctor) => <option key={String(doctor.doctorId ?? doctor.id)} value={String(doctor.doctorId ?? doctor.id)}>{String(doctor.name)}</option>)}</select></label>
      <label className="grid gap-1"><span className="font-medium">Nurse</span><select name="nurseId" className="rounded border p-2" required><option value="">Select a nurse</option>{(nurses ?? []).map((nurse) => <option key={String(nurse.nurseId ?? nurse.id)} value={String(nurse.nurseId ?? nurse.id)}>{String(nurse.name)}</option>)}</select></label>
      <SubmitButton disabled={busy}>{busy ? 'Registering…' : 'Register patient'}</SubmitButton>
    </form>
  </Page>
}

function PatientDetailPage() {
  const { patientId = '' } = useParams()
  const location = useLocation()
  const tab = location.pathname.endsWith('/billing') ? 'billing' : 'medicines'
  const { data: patient, error, loading } = useRequest<Patient>(`/api/patients/${patientId}`)
  const { data: medicines, error: medicineError, loading: medicinesLoading, setData: setMedicines } = useRequest<RecordValue[]>(`/api/patients/${patientId}/medicines`)
  const { data: bills, error: billError, loading: billsLoading } = useRequest<RecordValue[]>(`/billing/patient/${patientId}`)
  const [medicineMessage, setMedicineMessage] = useState('')
  const [medicineMessageIsError, setMedicineMessageIsError] = useState(false)
  const submitMedicine = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    try {
      const medicine = await api.post<RecordValue>(`/api/patients/${patientId}/medicines`, {
        name: data.get('name'),
        dosage: data.get('dosage'),
        frequency: data.get('frequency'),
        startDate: data.get('startDate'),
        endDate: data.get('endDate') || null,
        notes: data.get('notes') || null,
      })
      setMedicines([...(medicines ?? []), medicine])
      setMedicineMessage('Medicine added.')
      setMedicineMessageIsError(false)
      form.reset()
    } catch (reason) {
      setMedicineMessage(getError(reason))
      setMedicineMessageIsError(true)
    }
  }
  if (loading) return <Page title="Patient details"><p>Loading patient…</p></Page>
  if (error || !patient) return <Page title="Patient details"><Notice error>{error || 'Patient not found.'}</Notice></Page>
  return <Page title={patient.name}>
    <dl className="grid gap-2 rounded border bg-white p-4 sm:grid-cols-2">
      <dt className="font-medium">Email</dt><dd>{patient.email}</dd><dt className="font-medium">Address</dt><dd>{patient.address}</dd><dt className="font-medium">Date of birth</dt><dd>{patient.dateOfBirth}</dd><dt className="font-medium">Branch</dt><dd>{patient.branchName}</dd><dt className="font-medium">Admitted</dt><dd>{formatValue(patient.admittedAt)}</dd><dt className="font-medium">Discharged</dt><dd>{formatValue(patient.dischargedAt)}</dd>
    </dl>
    <nav className="flex gap-4 border-b">
      <Link to={`/patients/${patientId}/medicines`} className={`pb-2 ${tab === 'medicines' ? 'border-b-2 border-blue-700 font-medium' : ''}`}>Medicines</Link>
      <Link to={`/patients/${patientId}/billing`} className={`pb-2 ${tab === 'billing' ? 'border-b-2 border-blue-700 font-medium' : ''}`}>Billing</Link>
    </nav>
    {tab === 'medicines' ? <>
      {medicineError && <Notice error>{medicineError}</Notice>}
      {medicinesLoading ? <p>Loading medicines…</p> : <DataTable rows={medicines ?? []} columns={['name', 'dosage', 'frequency', 'startDate', 'endDate', 'notes']} />}
      {medicineMessage && <Notice error={medicineMessageIsError}>{medicineMessage}</Notice>}
      <details className="rounded border bg-white p-4"><summary className="cursor-pointer font-medium">Add medicine</summary>
        <form className="mt-4 grid max-w-xl gap-3" onSubmit={(event) => void submitMedicine(event)}>
          <Field label="Name" name="name" required /><Field label="Dosage" name="dosage" required /><Field label="Frequency" name="frequency" required /><Field label="Start date" name="startDate" type="date" required /><Field label="End date" name="endDate" type="date" /><TextAreaField label="Notes" name="notes" rows={2} /><SubmitButton>Add medicine</SubmitButton>
        </form>
      </details>
    </> : <>
      {billError && <Notice error>{billError}</Notice>}
      {billsLoading ? <p>Loading billing…</p> : <DataTable rows={bills ?? []} columns={['billingId', 'totalFees', 'status', 'createdAt', 'updatedAt']} empty="No billing records for this patient." />}
    </>}
  </Page>
}

function NotificationsPage() {
  const { data, error, loading } = useRequest<RecordValue[]>('/notifications')
  const notifications = useMemo(() => [...(data ?? [])].sort((a, b) => Date.parse(String(b.createdAt ?? '')) - Date.parse(String(a.createdAt ?? ''))), [data])
  return <Page title="Notifications">
    {error && <Notice error>{error}</Notice>}
    {loading ? <p>Loading notifications…</p> : notifications.length === 0 ? <Notice>No notifications.</Notice> : (
      <ol className="space-y-3">{notifications.map((item, index) => <li key={`${String(item.relatedEntityId ?? index)}-${String(item.createdAt ?? '')}`} className="rounded border bg-white p-4"><p className="font-medium">{String(item.type ?? 'Notification')}</p><p>{String(item.message ?? '')}</p><time className="mt-2 block text-sm text-gray-600">{formatValue(item.createdAt)}</time></li>)}</ol>
    )}
  </Page>
}

function MetricCards({ data }: { data: RecordValue }) {
  return <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
    {Object.entries(data).map(([label, value]) => <div key={label} className="rounded border bg-white p-4"><p className="capitalize text-gray-600">{label.replace(/([A-Z])/g, ' $1')}</p><p className="mt-2 text-xl font-semibold">{formatValue(value)}</p></div>)}
  </div>
}

function TrendChart({ rows, valueKey, title }: { rows: RecordValue[]; valueKey: string; title: string }) {
  const values = rows.map((row) => Number(row[valueKey] ?? 0))
  const max = Math.max(1, ...values)
  const points = values.map((value, index) => `${values.length < 2 ? 10 : 10 + index * 280 / (values.length - 1)},${110 - value * 90 / max}`).join(' ')
  return <section className="rounded border bg-white p-4">
    <h3 className="mb-3 font-medium">{title}</h3>
    {values.length === 0 ? <p>No trend data.</p> : <svg viewBox="0 0 300 120" className="h-40 w-full" role="img" aria-label={title}>
      <line x1="10" y1="110" x2="290" y2="110" stroke="currentColor" />
      <polyline fill="none" stroke="#1d4ed8" strokeWidth="3" points={points} />
      {values.map((value, index) => <circle key={index} cx={values.length < 2 ? 10 : 10 + index * 280 / (values.length - 1)} cy={110 - value * 90 / max} r="3" fill="#1d4ed8"><title>{String(value)}</title></circle>)}
    </svg>}
  </section>
}

function AnalyticsPage() {
  const { data: overview, error: overviewError, loading: overviewLoading } = useRequest<RecordValue>('/analytics/overview')
  const { data: branches, error: branchError } = useRequest<RecordValue[]>('/analytics/branches')
  const { data: doctors, error: doctorError } = useRequest<RecordValue[]>('/analytics/doctors/workload')
  const { data: nurses, error: nurseError } = useRequest<RecordValue[]>('/analytics/nurses/workload')
  const [branchId, setBranchId] = useState('')
  const [from, setFrom] = useState(() => `${new Date().getFullYear()}-01-01`)
  const [to, setTo] = useState(() => new Date().toISOString().slice(0, 10))
  const query = `from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}`
  const { data: trends, error: trendsError } = useRequest<RecordValue[]>(branchId ? `/analytics/branches/${branchId}/trends?${query}` : '')
  const { data: billing, error: billingError } = useRequest<RecordValue>(branchId ? `/analytics/billing/health?branchId=${branchId}&${query}` : '')
  const { data: stay, error: stayError } = useRequest<RecordValue>(branchId ? `/analytics/branches/${branchId}/length-of-stay?${query}` : '')
  const issues = [overviewError, branchError, doctorError, nurseError, trendsError, billingError, stayError].filter(Boolean)
  return <Page title="Analytics">
    {issues.map((issue, index) => <Notice key={index} error>{issue}</Notice>)}
    {overviewLoading ? <p>Loading overview…</p> : overview && <MetricCards data={overview} />}
    <h2 className="text-xl font-semibold">Branch comparison</h2>
    <DataTable rows={branches ?? []} columns={['branchName', 'doctorCount', 'nurseCount', 'activePatientCount', 'totalPatientsHandled', 'revenueCollected', 'pendingAmount']} />
    <h2 className="text-xl font-semibold">Workload</h2>
    <div className="grid gap-4 lg:grid-cols-2"><div><h3 className="mb-2 font-medium">Doctors</h3><DataTable rows={doctors ?? []} columns={['staffName', 'activePatientCount', 'totalPatientsHandled']} /></div><div><h3 className="mb-2 font-medium">Nurses</h3><DataTable rows={nurses ?? []} columns={['staffName', 'activePatientCount', 'totalPatientsHandled']} /></div></div>
    <section className="space-y-3 rounded border bg-gray-100 p-4">
      <h2 className="text-xl font-semibold">Branch trends and health</h2>
      <div className="grid gap-3 sm:grid-cols-3">
        <label className="grid gap-1"><span>Branch</span><select value={branchId} onChange={(event) => setBranchId(event.target.value)} className="rounded border p-2"><option value="">Select a branch</option>{(branches ?? []).map((branch) => <option key={String(branch.branchId)} value={String(branch.branchId)}>{String(branch.branchName)}</option>)}</select></label>
        <Field label="From" type="date" value={from} onChange={(event) => setFrom(event.target.value)} />
        <Field label="To" type="date" value={to} onChange={(event) => setTo(event.target.value)} />
      </div>
      {branchId && <>
        <div className="grid gap-4 lg:grid-cols-2"><TrendChart rows={trends ?? []} valueKey="patientsAdmitted" title="Patients admitted" /><TrendChart rows={trends ?? []} valueKey="revenueCollected" title="Revenue collected" /></div>
        <div className="grid gap-4 lg:grid-cols-2"><section><h3 className="mb-2 font-medium">Billing health</h3>{billing ? <MetricCards data={billing} /> : <p>Loading billing health…</p>}</section><section><h3 className="mb-2 font-medium">Length of stay</h3>{stay ? <MetricCards data={stay} /> : <p>Loading length of stay…</p>}</section></div>
      </>}
    </section>
  </Page>
}

function App() {
  return (
    <Routes>
      <Route element={<PublicOnlyRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>
      <Route path="/get-started" element={<GetStartedPage />} />
      <Route path="/" element={<HomeRoute />} />
      <Route element={<AccessRoute />}>
        <Route element={<AppShell />}>
          <Route path="/hospital/doctors" element={<StaffPage kind="doctors" />} />
          <Route path="/hospital/nurses" element={<StaffPage kind="nurses" />} />
          <Route path="/patients" element={<PatientsPage />} />
          <Route path="/patients/new" element={<PatientRegistrationPage />} />
          <Route path="/patients/:patientId" element={<Navigate to="medicines" replace />} />
          <Route path="/patients/:patientId/medicines" element={<PatientDetailPage />} />
          <Route path="/patients/:patientId/billing" element={<PatientDetailPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route element={<AdminRoute />}>
            <Route path="/hospital/branches" element={<BranchesPage />} />
            <Route path="/hospital/invite-code" element={<InviteCodePage />} />
            <Route path="/analytics" element={<AnalyticsPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
