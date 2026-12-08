import { useEffect, useState } from 'react'
import api from '../services/api'

function Events() {

    const [events, setEvents] = useState([])

    const [formData, setFormData] = useState({
        eventName: '',
        description: '',
        startDate: '',
        endDate: ''
    })

    const [editingEventId, setEditingEventId] = useState(null)

    const [selectedEventId, setSelectedEventId] = useState(null)
    const [members, setMembers] = useState([])
    const [membersLoading, setMembersLoading] = useState(false)

    const [memberUserId, setMemberUserId] = useState('')
    const [addingMember, setAddingMember] = useState(false)
    const [removingMemberId, setRemovingMemberId] = useState(null)

    const [loading, setLoading] = useState(true)
    const [submitting, setSubmitting] = useState(false)

    const [errorMessage, setErrorMessage] = useState('')
    const [successMessage, setSuccessMessage] = useState('')

    // Fetch all events
    const fetchEvents = async () => {

        try {

            setLoading(true)

            const response = await api.get('/events')

            setEvents(response.data)

            setErrorMessage('')

        } catch (error) {

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Unable to load events.'
            )

        } finally {

            setLoading(false)

        }
    }

    // Handle form input changes
    const handleChange = (e) => {

        const { name, value } = e.target

        setFormData({
            ...formData,
            [name]: value
        })

    }

    // Create or update event
    const handleSubmit = async (e) => {

        e.preventDefault()

        setErrorMessage('')
        setSuccessMessage('')

        if (formData.endDate < formData.startDate) {

            setErrorMessage(
                'End date cannot be earlier than start date.'
            )

            return

        }

        try {

            setSubmitting(true)

            if (editingEventId) {

                await api.put(
                    `/events/${editingEventId}`,
                    formData
                )

                setSuccessMessage('Event updated successfully!')

            } else {

                await api.post('/events', formData)

                setSuccessMessage('Event created successfully!')

            }

            resetForm()

            await fetchEvents()

        } catch (error) {

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Operation failed.'
            )

        } finally {

            setSubmitting(false)

        }

    }

    // Edit event
    const handleEdit = (event) => {

        setEditingEventId(event.id)

        setFormData({
            eventName: event.eventName,
            description: event.description || '',
            startDate: event.startDate,
            endDate: event.endDate
        })

        setErrorMessage('')
        setSuccessMessage('')

        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        })

    }

    // Delete event
    const handleDelete = async (eventId) => {

        const confirmed = window.confirm(
            'Are you sure you want to delete this event?'
        )

        if (!confirmed) return

        try {

            setErrorMessage('')
            setSuccessMessage('')

            await api.delete(`/events/${eventId}`)

            setSuccessMessage('Event deleted successfully!')

            if (editingEventId === eventId) {
                resetForm()
            }

            if (selectedEventId === eventId) {

                setSelectedEventId(null)
                setMembers([])
                setMemberUserId('')

            }

            await fetchEvents()

        } catch (error) {

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Unable to delete event.'
            )

        }

    }

    // Reset form
    const resetForm = () => {

        setEditingEventId(null)

        setFormData({
            eventName: '',
            description: '',
            startDate: '',
            endDate: ''
        })

    }

    // Fetch event members
    const handleViewMembers = async (eventId) => {

        try {

            setMembersLoading(true)
            setErrorMessage('')

            setSelectedEventId(eventId)
            setMembers([])

            const response = await api.get(
                `/events/${eventId}/members`
            )

            setMembers(response.data)

        } catch (error) {

            setMembers([])

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Unable to load event members.'
            )

        } finally {

            setMembersLoading(false)

        }

    }

    // Add member to event
    const handleAddMember = async (e) => {

        e.preventDefault()

        if (!memberUserId.trim()) {

            setErrorMessage('Please enter a User ID.')

            return

        }

        try {

            setAddingMember(true)
            setErrorMessage('')
            setSuccessMessage('')

            await api.post(
                `/events/${selectedEventId}/members/${memberUserId}`
            )

            setMemberUserId('')

            await handleViewMembers(selectedEventId)
            await fetchEvents()

            setSuccessMessage('Member added successfully!')

        } catch (error) {

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Unable to add member.'
            )

        } finally {

            setAddingMember(false)

        }

    }

    // Remove member from event
    const handleRemoveMember = async (userId) => {

        const confirmed = window.confirm(
            'Are you sure you want to remove this member from the event?'
        )

        if (!confirmed) return

        try {

            setRemovingMemberId(userId)
            setErrorMessage('')
            setSuccessMessage('')

            await api.delete(
                `/events/${selectedEventId}/members/${userId}`
            )

            await handleViewMembers(selectedEventId)
            await fetchEvents()

            setSuccessMessage('Member removed successfully!')

        } catch (error) {

            const responseData = error.response?.data

            setErrorMessage(
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Unable to remove member.'
            )

        } finally {

            setRemovingMemberId(null)

        }

    }

    // Load events when page opens
    useEffect(() => {

        let isMounted = true

        const loadEvents = async () => {

            try {

                const response = await api.get('/events')

                if (isMounted) {

                    setEvents(response.data)
                    setErrorMessage('')

                }

            } catch (error) {

                const responseData = error.response?.data

                if (isMounted) {

                    setErrorMessage(
                        typeof responseData === 'string'
                            ? responseData
                            : responseData?.message || 'Unable to load events.'
                    )

                }

            } finally {

                if (isMounted) {
                    setLoading(false)
                }

            }

        }

        loadEvents()

        return () => {
            isMounted = false
        }

    }, [])

    return (

        <div className="events-page">

            <h1>Events Management</h1>

            <p>Manage your team events and trips here.</p>

            {/* Create / Update Event Form */}

            <div className="event-form-card">

                <h2>
                    {editingEventId ? 'Edit Event' : 'Create New Event'}
                </h2>

                <form onSubmit={handleSubmit}>

                    <div className="event-form-group">

                        <label>Event Name</label>

                        <input
                            type="text"
                            name="eventName"
                            value={formData.eventName}
                            onChange={handleChange}
                            maxLength="150"
                            required
                        />

                    </div>

                    <div className="event-form-group">

                        <label>Description</label>

                        <textarea
                            name="description"
                            value={formData.description}
                            onChange={handleChange}
                            maxLength="500"
                            rows="3"
                        />

                    </div>

                    <div className="event-form-row">

                        <div className="event-form-group">

                            <label>Start Date</label>

                            <input
                                type="date"
                                name="startDate"
                                value={formData.startDate}
                                onChange={handleChange}
                                required
                            />

                        </div>

                        <div className="event-form-group">

                            <label>End Date</label>

                            <input
                                type="date"
                                name="endDate"
                                value={formData.endDate}
                                onChange={handleChange}
                                required
                            />

                        </div>

                    </div>

                    <button
                        type="submit"
                        className="create-event-button"
                        disabled={submitting}
                    >

                        {submitting
                            ? 'Please wait...'
                            : editingEventId
                                ? 'Update Event'
                                : 'Create Event'}

                    </button>

                    {editingEventId && (

                        <button
                            type="button"
                            className="cancel-edit-button"
                            onClick={resetForm}
                        >
                            Cancel
                        </button>

                    )}

                </form>

            </div>

            {/* Success Message */}

            {successMessage && (

                <p className="success-message">
                    {successMessage}
                </p>

            )}

            {/* Error Message */}

            {errorMessage && (

                <p className="error-message">
                    {errorMessage}
                </p>

            )}

            {/* Events List */}

            <h2 className="events-heading">
                My Events
            </h2>

            {loading && <p>Loading events...</p>}

            {!loading && events.length === 0 && (

                <p>No events found. Create your first event!</p>

            )}

            {!loading && events.length > 0 && (

                <div className="events-grid">

                    {events.map((event) => (

                        <div
                            className="event-card"
                            key={event.id}
                        >

                            <h3>{event.eventName}</h3>

                            <p>
                                {event.description || 'No description available'}
                            </p>

                            <p>
                                <strong>Start Date:</strong> {event.startDate}
                            </p>

                            <p>
                                <strong>End Date:</strong> {event.endDate}
                            </p>

                            <div className="event-stats">

                                <span>
                                    Members: {event.totalMembers}
                                </span>

                                <span>
                                    Expenses: {event.totalExpenses}
                                </span>

                            </div>

                            <div className="event-actions">

                                <button
                                    className="edit-event-button"
                                    onClick={() => handleEdit(event)}
                                >
                                    Edit
                                </button>

                                <button
                                    className="delete-event-button"
                                    onClick={() => handleDelete(event.id)}
                                >
                                    Delete
                                </button>

                            </div>

                            <button
                                className="view-members-button"
                                onClick={() => handleViewMembers(event.id)}
                            >
                                View Members
                            </button>

                        </div>

                    ))}

                </div>

            )}

            {/* Event Members Section */}

            {selectedEventId !== null && (

                <div className="members-section">

                    <h2>Event Members</h2>

                    {/* Add Member Form */}

                    <form
                        className="add-member-form"
                        onSubmit={handleAddMember}
                    >

                        <input
                            type="number"
                            placeholder="Enter User ID"
                            value={memberUserId}
                            onChange={(e) => setMemberUserId(e.target.value)}
                            min="1"
                            required
                        />

                        <button
                            type="submit"
                            disabled={addingMember || membersLoading}
                        >

                            {addingMember ? 'Adding...' : 'Add Member'}

                        </button>

                    </form>

                    {/* Members Loading */}

                    {membersLoading && <p>Loading members...</p>}

                    {/* Empty Members */}

                    {!membersLoading && members.length === 0 && (

                        <p>No members found for this event.</p>

                    )}

                    {/* Members List */}

                    {!membersLoading && members.length > 0 && (

                        <div className="members-grid">

                            {members.map((member) => (

                                <div
                                    className="member-card"
                                    key={member.id}
                                >

                                    <h3>{member.fullName}</h3>

                                    <p>
                                        <strong>Email:</strong> {member.email}
                                    </p>

                                    <p>
                                        <strong>Phone:</strong> {member.phoneNumber}
                                    </p>

                                    <p>
                                        <strong>User ID:</strong> {member.id}
                                    </p>

                                    <button
                                        className="remove-member-button"
                                        onClick={() => handleRemoveMember(member.id)}
                                        disabled={removingMemberId === member.id}
                                    >

                                        {removingMemberId === member.id
                                            ? 'Removing...'
                                            : 'Remove Member'}

                                    </button>

                                </div>

                            ))}

                        </div>

                    )}

                </div>

            )}

        </div>

    )

}

export default Events