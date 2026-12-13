import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { api } from '../../api'
import { useRequest } from '../../shared/hooks/useRequest'
import type { Branch, Patient, RecordValue } from '../../shared/types'
import { DataTable, Field, Notice, Page, SubmitButton, TextAreaField } from '../../shared/components/ui'
import { formatValue, getError } from '../../shared/utils'

export function PatientsPage() {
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

export function PatientRegistrationPage() {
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

export function PatientDetailPage() {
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
