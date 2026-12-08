import { useEffect, useMemo, useState } from 'react'
import { api } from './api.js'

const emptyFacultyForm = { employeeId: '', firstName: '', lastName: '', email: '', title: '', photographPath: '', version: 0, courseIds: [] }

function courseLabel(course) {
  const schedule = course.schedules.map(item => `${item.dayOfWeek.slice(0, 3)} ${item.startTime.slice(0, 5)}-${item.endTime.slice(0, 5)}`).join(', ')
  return `${course.courseCode} - ${course.name}${schedule ? ` (${schedule})` : ''}${course.assignedFaculty ? ` [${course.assignedFaculty}]` : ''}`
}

function scheduleLabel(schedule) {
  return `${schedule.dayOfWeek} ${schedule.startTime.slice(0, 5)}-${schedule.endTime.slice(0, 5)}`
}

function findTimetableConflicts(courseIds, courses) {
  const selected = courseIds.map(id => courses.find(course => course.courseId === id)).filter(Boolean)
  const conflicts = []
  for (let leftIndex = 0; leftIndex < selected.length; leftIndex += 1) {
    for (let rightIndex = leftIndex + 1; rightIndex < selected.length; rightIndex += 1) {
      const left = selected[leftIndex]
      const right = selected[rightIndex]
      for (const leftSchedule of left.schedules) {
        for (const rightSchedule of right.schedules) {
          const overlaps = leftSchedule.dayOfWeek === rightSchedule.dayOfWeek
            && leftSchedule.startTime < rightSchedule.endTime
            && rightSchedule.startTime < leftSchedule.endTime
          if (overlaps) conflicts.push({ left, right, leftSchedule, rightSchedule })
        }
      }
    }
  }
  return conflicts
}

export default function App() {
  const [me, setMe] = useState(null)
  const [faculty, setFaculty] = useState([])
  const [selectedId, setSelectedId] = useState('')
  const [form, setForm] = useState(emptyFacultyForm)
  const [courses, setCourses] = useState([])
  const [courseToAdd, setCourseToAdd] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [courseSaveError, setCourseSaveError] = useState('')

  const isAdmin = me?.role === 'ADMIN'
  const timetableConflicts = useMemo(() => findTimetableConflicts(form.courseIds, courses), [form.courseIds, courses])
  const conflictingCourseIds = useMemo(() => new Set(timetableConflicts.flatMap(item => [item.left.courseId, item.right.courseId])), [timetableConflicts])

  useEffect(() => { initialise() }, [])

  async function initialise() {
    setLoading(true); setError('')
    try {
      const current = await api.me()
      setMe(current)
      if (current.role === 'ADMIN') {
        const records = await api.faculty()
        setFaculty(records)
        if (records.length) await chooseFaculty(records[0].employeeId)
      } else if (current.employeeId) {
        await chooseFaculty(current.employeeId)
      } else {
        setError('Your Google account is not linked to an employee record.')
      }
    } catch (requestError) { setError(requestError.message) }
    finally { setLoading(false) }
  }

  async function chooseFaculty(employeeId) {
    setError(''); setMessage(''); setCourseSaveError(''); setSelectedId(employeeId)
    try {
      const [record, options] = await Promise.all([api.facultyById(employeeId), api.courses(employeeId)])
      setForm({ ...record, photographPath: record.photographPath ?? '', courseIds: record.courseIds.map(Number) })
      setCourses(options)
      setCourseToAdd('')
    } catch (requestError) { setError(requestError.message) }
  }

  function updateFacultyField(event) {
    const { name, value } = event.target
    setForm(current => ({ ...current, [name]: value }))
  }

  function addCourse() {
    const courseId = Number(courseToAdd)
    if (!courseId || form.courseIds.includes(courseId)) return
    setForm(current => ({ ...current, courseIds: [...current.courseIds, courseId] }))
    setCourseSaveError('')
    setCourseToAdd('')
  }

  function removeCourse(courseId) {
    setForm(current => ({ ...current, courseIds: current.courseIds.filter(id => id !== courseId) }))
    setCourseSaveError('')
  }

  async function uploadPhoto(event) {
    const [file] = event.target.files
    if (!file || !selectedId) return
    setUploading(true); setError(''); setMessage('')
    try {
      const result = await api.uploadPhoto(selectedId, file)
      setForm(current => ({ ...current, photographPath: result.photographPath ?? '' }))
      setMessage('Photograph selected. Click Save profile and courses to apply it.')
    } catch (requestError) { setError(requestError.message) }
    finally { setUploading(false); event.target.value = '' }
  }

  async function saveFaculty(event) {
    event.preventDefault()
    setError(''); setMessage(''); setCourseSaveError('')
    if (timetableConflicts.length > 0) {
      setCourseSaveError('Resolve the timetable conflict shown below before saving.')
      return
    }
    setSaving(true)
    try {
      const saved = await api.saveFaculty(selectedId, { ...form, courseIds: form.courseIds.map(Number) })
      setForm({ ...saved, photographPath: saved.photographPath ?? '', courseIds: saved.courseIds.map(Number) })
      setSelectedId(saved.employeeId)
      setMessage('Faculty details and course assignments saved successfully.')
      if (isAdmin) {
        setFaculty(await api.faculty())
        setCourses(await api.courses(saved.employeeId))
      }
    } catch (requestError) {
      setError(requestError.message)
      if (requestError.message.includes('Timetable conflict') || requestError.message.includes('course')) setCourseSaveError(requestError.message)
    }
    finally { setSaving(false) }
  }

  async function logout() {
    setError('')
    try {
      await api.logout()
      setMe(null)
      setFaculty([])
      setSelectedId('')
      setForm(emptyFacultyForm)
      setCourses([])
      setMessage('You have been logged out.')
    } catch (requestError) { setError(requestError.message) }
  }

  if (loading) return <main className="centered">Loading Faculty Details...</main>

  return <main className="page">
    <header>
      <div><p className="eyebrow">Academic ERP</p><h1>Faculty Details Modify</h1></div>
      {me && <div className="identity"><strong>{isAdmin ? 'Admin' : 'Faculty user'}</strong><span>{me.email}</span><button type="button" className="logout-button" onClick={logout}>Log out</button></div>}
    </header>

    {error && <div role="alert" className="alert error">{error}</div>}
    {!me && <button type="button" onClick={api.googleLogin}>Sign in with Google</button>}
    {message && <div role="status" className="alert success">{message}</div>}

    {isAdmin && <label className="faculty-picker">Employee / faculty record
      <select value={selectedId} onChange={event => chooseFaculty(event.target.value)}>
        {faculty.map(item => <option key={item.employeeId} value={item.employeeId}>{item.employeeId} - {item.firstName} {item.lastName}</option>)}
      </select>
    </label>}

    {selectedId && <form onSubmit={saveFaculty} className="form-card">
      <section><h2>Profile</h2><div className="grid">
        <Field label="Employee ID" name="employeeId" value={form.employeeId} onChange={updateFacultyField} disabled={!isAdmin} required />
        <Field label="Title" name="title" value={form.title} onChange={updateFacultyField} required />
        <Field label="First name" name="firstName" value={form.firstName} onChange={updateFacultyField} required />
        <Field label="Last name" name="lastName" value={form.lastName} onChange={updateFacultyField} required />
        <Field label="Email" name="email" type="email" value={form.email} onChange={updateFacultyField} required />
      </div></section>

      <section><h2>Photograph</h2><div className="photo-row">
        {form.photographPath ? <img className="avatar" src={api.photoUrl(form.photographPath)} alt="Faculty photograph" /> : <div className="avatar placeholder">No photo</div>}
        <div><input type="file" accept="image/jpeg,image/png,image/webp" onChange={uploadPhoto} disabled={uploading || saving} />
          <p className="hint">JPG, PNG, or WEBP, up to 5 MB.</p>
          {form.photographPath && <button type="button" className="link-button" onClick={() => setForm(current => ({ ...current, photographPath: '' }))}>Remove photo on next profile save</button>}
        </div>
      </div></section>

      <section><h2>Assigned courses</h2>
        {!isAdmin && <p className="hint">Faculty users can view their assigned courses. Only an Admin can change them.</p>}
        {(courseSaveError || timetableConflicts.length > 0) && <div role="alert" className="alert error course-error">
          {courseSaveError && <p>{courseSaveError}</p>}
          {timetableConflicts.map((conflict, index) => <p key={`${conflict.left.courseId}-${conflict.right.courseId}-${index}`}>
            <strong>Conflict:</strong> {conflict.left.courseCode} - {conflict.left.name} ({scheduleLabel(conflict.leftSchedule)}) overlaps with {conflict.right.courseCode} - {conflict.right.name} ({scheduleLabel(conflict.rightSchedule)}).
          </p>)}
        </div>}
        {isAdmin && <div className="course-picker">
          <label>Courses (dropdown selection)
            <select value={courseToAdd} onChange={event => setCourseToAdd(event.target.value)} disabled={saving}>
              <option value="">Select a course</option>
              {courses.filter(course => !form.courseIds.includes(course.courseId)).map(course => <option key={course.courseId} value={course.courseId}>{courseLabel(course)}</option>)}
            </select>
          </label>
          <button type="button" onClick={addCourse} disabled={!courseToAdd || saving}>Add course</button>
        </div>}
        <div className="selected-courses">
          {form.courseIds.length === 0 && <p className="hint">No courses selected.</p>}
          {form.courseIds.map(courseId => {
            const course = courses.find(item => item.courseId === courseId)
            return <div className={`selected-course ${conflictingCourseIds.has(courseId) ? 'conflicting' : ''}`} key={courseId}><span>{course ? courseLabel(course) : `Course ${courseId}`}</span>{isAdmin && <button type="button" className="link-button" onClick={() => removeCourse(courseId)} disabled={saving}>Remove</button>}</div>
          })}
        </div>
        {isAdmin && <p className="hint">Selecting a course assigned elsewhere transfers it to this faculty member when you save.</p>}
      </section>

      <footer><button type="button" className="secondary" onClick={() => chooseFaculty(selectedId)} disabled={saving || uploading}>Discard profile changes</button>
        <button type="submit" disabled={saving || uploading}>{uploading ? 'Uploading...' : saving ? 'Saving...' : 'Save profile and courses'}</button>
      </footer>
    </form>}
  </main>
}

function Field({ label, ...props }) {
  return <label>{label}<input {...props} /></label>
}
