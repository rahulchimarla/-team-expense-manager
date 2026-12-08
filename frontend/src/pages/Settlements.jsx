import { useEffect, useState } from 'react'
import api from '../services/api'

function Settlements() {
    // Events
    const [events, setEvents] = useState([])
    const [selectedEventId, setSelectedEventId] = useState('')

    // Settlement suggestions
    const [settlements, setSettlements] = useState([])

    // Event members
    const [members, setMembers] = useState([])

    // Saved settlement records
    const [savedSettlements, setSavedSettlements] = useState([])

    // Loading states
    const [eventsLoading, setEventsLoading] = useState(true)
    const [settlementsLoading, setSettlementsLoading] = useState(false)
    const [membersLoading, setMembersLoading] = useState(false)
    const [savedSettlementsLoading, setSavedSettlementsLoading] = useState(false)
    const [creatingSettlement, setCreatingSettlement] = useState(false)
    const [updatingSettlementId, setUpdatingSettlementId] = useState(null)
    const [deletingSettlementId, setDeletingSettlementId] = useState(null)

    // Messages
    const [errorMessage, setErrorMessage] = useState('')
    const [successMessage, setSuccessMessage] = useState('')

    // Create settlement form
    const [fromUserId, setFromUserId] = useState('')
    const [toUserId, setToUserId] = useState('')
    const [amount, setAmount] = useState('')

    // Format currency
    const formatCurrency = (value) => {
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR'
        }).format(Number(value) || 0)
    }

    // Extract API error message
    const getErrorMessage = (error, fallback) => {
        const data = error.response?.data

        if (typeof data === 'string') {
            return data
        }

        return data?.message || data?.error || fallback
    }

    // STEP 1: Fetch all events
    useEffect(() => {
        let isMounted = true

        const loadEvents = async () => {
            try {
                const response = await api.get('/events')

                if (!isMounted) return

                const eventList = response.data || []

                setEvents(eventList)

                if (eventList.length > 0) {
                    setSelectedEventId(String(eventList[0].id))
                }
            } catch (error) {
                if (isMounted) {
                    setErrorMessage(
                        getErrorMessage(error, 'Failed to load events.')
                    )
                }
            } finally {
                if (isMounted) {
                    setEventsLoading(false)
                }
            }
        }

        loadEvents()

        return () => {
            isMounted = false
        }
    }, [])

    // STEP 2: Fetch settlement suggestions
    useEffect(() => {
        if (!selectedEventId) return

        let isMounted = true

        const loadSettlements = async () => {
            try {
                const response = await api.get(
                    `/events/${selectedEventId}/settlements`
                )

                if (isMounted) {
                    setSettlements(response.data || [])
                    setErrorMessage('')
                }
            } catch (error) {
                if (isMounted) {
                    setErrorMessage(
                        getErrorMessage(
                            error,
                            'Failed to load settlement suggestions.'
                        )
                    )
                }
            } finally {
                if (isMounted) {
                    setSettlementsLoading(false)
                }
            }
        }

        const startLoading = async () => {
            setSettlementsLoading(true)
            await loadSettlements()
        }

        startLoading()

        return () => {
            isMounted = false
        }
    }, [selectedEventId])

    // STEP 3: Fetch event members
    useEffect(() => {
        if (!selectedEventId) return

        let isMounted = true

        const loadMembers = async () => {
            try {
                const response = await api.get(
                    `/events/${selectedEventId}/members`
                )

                if (isMounted) {
                    setMembers(response.data || [])
                }
            } catch (error) {
                if (isMounted) {
                    setErrorMessage(
                        getErrorMessage(error, 'Failed to load event members.')
                    )
                }
            } finally {
                if (isMounted) {
                    setMembersLoading(false)
                }
            }
        }

        const startLoading = async () => {
            setMembersLoading(true)
            await loadMembers()
        }

        startLoading()

        return () => {
            isMounted = false
        }
    }, [selectedEventId])

    // STEP 4: Fetch saved settlement records
    useEffect(() => {
        if (!selectedEventId) return

        let isMounted = true

        const loadSavedSettlements = async () => {
            try {
                const response = await api.get(
                    `/events/${selectedEventId}/settlements/records`
                )

                if (isMounted) {
                    setSavedSettlements(response.data || [])
                }
            } catch (error) {
                if (isMounted) {
                    setErrorMessage(
                        getErrorMessage(
                            error,
                            'Failed to load saved settlement records.'
                        )
                    )
                }
            } finally {
                if (isMounted) {
                    setSavedSettlementsLoading(false)
                }
            }
        }

        const startLoading = async () => {
            setSavedSettlementsLoading(true)
            await loadSavedSettlements()
        }

        startLoading()

        return () => {
            isMounted = false
        }
    }, [selectedEventId])

    // STEP 5: Handle event selection
    const handleEventChange = (event) => {
        setSelectedEventId(event.target.value)
        setSavedSettlements([])

        // Reset form when event changes
        setFromUserId('')
        setToUserId('')
        setAmount('')

        setSuccessMessage('')
        setErrorMessage('')
    }

    // STEP 6: Create settlement
    const handleCreateSettlement = async (event) => {
        event.preventDefault()

        setErrorMessage('')
        setSuccessMessage('')

        // Validate payer
        if (!fromUserId) {
            setErrorMessage('Please select a payer.')
            return
        }

        // Validate receiver
        if (!toUserId) {
            setErrorMessage('Please select a receiver.')
            return
        }

        // Prevent same user
        if (fromUserId === toUserId) {
            setErrorMessage(
                'Payer and receiver cannot be the same person.'
            )
            return
        }

        // Validate amount
        if (!amount || Number(amount) <= 0) {
            setErrorMessage('Please enter a valid settlement amount.')
            return
        }

        const settlementData = {
            fromUserId: Number(fromUserId),
            toUserId: Number(toUserId),
            amount: Number(amount)
        }

        try {
            setCreatingSettlement(true)

            await api.post(
                `/events/${selectedEventId}/settlements`,
                settlementData
            )

            setSuccessMessage('Settlement created successfully!')

            // Reset form
            setFromUserId('')
            setToUserId('')
            setAmount('')

            // Refresh suggestions
            const response = await api.get(
                `/events/${selectedEventId}/settlements`
            )

            setSettlements(response.data || [])

            // Refresh saved settlement records
            const recordsResponse = await api.get(
                `/events/${selectedEventId}/settlements/records`
            )

            setSavedSettlements(recordsResponse.data || [])

        } catch (error) {
            setErrorMessage(
                getErrorMessage(error, 'Failed to create settlement.')
            )
        } finally {
            setCreatingSettlement(false)
        }
    }

    // STEP 7: Mark a saved settlement as completed
    const handleCompleteSettlement = async (settlementId) => {
        setErrorMessage('')
        setSuccessMessage('')

        try {
            setUpdatingSettlementId(settlementId)

            await api.patch(`/settlements/${settlementId}/complete`)

            setSuccessMessage('Settlement marked as completed.')

            // Refresh saved records
            const response = await api.get(
                `/events/${selectedEventId}/settlements/records`
            )

            setSavedSettlements(response.data || [])

        } catch (error) {
            setErrorMessage(
                getErrorMessage(error, 'Failed to complete settlement.')
            )
        } finally {
            setUpdatingSettlementId(null)
        }
    }

    // STEP 8: Delete a saved settlement
    const handleDeleteSettlement = async (settlementId) => {
        const confirmed = window.confirm(
            'Are you sure you want to delete this settlement record?'
        )

        if (!confirmed) return

        setErrorMessage('')
        setSuccessMessage('')

        try {
            setDeletingSettlementId(settlementId)

            await api.delete(`/settlements/${settlementId}`)

            setSuccessMessage('Settlement record deleted successfully.')

            // Refresh saved records
            const response = await api.get(
                `/events/${selectedEventId}/settlements/records`
            )

            setSavedSettlements(response.data || [])

        } catch (error) {
            setErrorMessage(
                getErrorMessage(error, 'Failed to delete settlement.')
            )
        } finally {
            setDeletingSettlementId(null)
        }
    }

    // STEP 9: Calculate total suggested amount
    const totalSettlementAmount = settlements.reduce(
        (total, settlement) =>
            total + Number(settlement.amount || 0),
        0
    )

    return (
        <div style={styles.container}>

            {/* PAGE HEADER */}
            <div style={styles.header}>
                <div>
                    <h1 style={styles.heading}>Settlements</h1>

                    <p style={styles.subtitle}>
                        See who owes money and who should receive it.
                    </p>
                </div>
            </div>

            {/* EVENT SELECTION */}
            <div style={styles.section}>
                <label style={styles.label}>Select Event</label>

                {eventsLoading ? (
                    <p>Loading events...</p>
                ) : events.length === 0 ? (
                    <p>No events available. Create an event first.</p>
                ) : (
                    <select
                        value={selectedEventId}
                        onChange={handleEventChange}
                        style={styles.select}
                    >
                        {events.map((event) => (
                            <option key={event.id} value={event.id}>
                                {event.eventName}
                            </option>
                        ))}
                    </select>
                )}
            </div>

            {/* ERROR MESSAGE */}
            {errorMessage && (
                <div style={styles.error}>
                    {errorMessage}
                </div>
            )}

            {/* SUCCESS MESSAGE */}
            {successMessage && (
                <div style={styles.success}>
                    {successMessage}
                </div>
            )}

            {/* CREATE SETTLEMENT */}
            {selectedEventId && (
                <div style={styles.formSection}>
                    <h2 style={styles.sectionHeading}>
                        Create Settlement
                    </h2>

                    <p style={styles.sectionDescription}>
                        Record a payment between two event members.
                    </p>

                    {membersLoading ? (
                        <p>Loading event members...</p>
                    ) : members.length < 2 ? (
                        <p>
                            At least two event members are required
                            to create a settlement.
                        </p>
                    ) : (
                        <form onSubmit={handleCreateSettlement}>

                            <div style={styles.formGrid}>

                                {/* PAYER */}
                                <div>
                                    <label style={styles.label}>
                                        Payer
                                    </label>

                                    <select
                                        value={fromUserId}
                                        onChange={(event) =>
                                            setFromUserId(event.target.value)
                                        }
                                        style={styles.select}
                                    >
                                        <option value="">
                                            Select Payer
                                        </option>

                                        {members.map((member) => (
                                            <option
                                                key={member.id}
                                                value={member.id}
                                            >
                                                {member.fullName}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                {/* RECEIVER */}
                                <div>
                                    <label style={styles.label}>
                                        Receiver
                                    </label>

                                    <select
                                        value={toUserId}
                                        onChange={(event) =>
                                            setToUserId(event.target.value)
                                        }
                                        style={styles.select}
                                    >
                                        <option value="">
                                            Select Receiver
                                        </option>

                                        {members.map((member) => (
                                            <option
                                                key={member.id}
                                                value={member.id}
                                            >
                                                {member.fullName}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                {/* AMOUNT */}
                                <div>
                                    <label style={styles.label}>
                                        Settlement Amount (₹)
                                    </label>

                                    <input
                                        type="number"
                                        value={amount}
                                        onChange={(event) =>
                                            setAmount(event.target.value)
                                        }
                                        placeholder="Enter amount"
                                        min="0.01"
                                        step="0.01"
                                        style={styles.input}
                                    />
                                </div>

                            </div>

                            <button
                                type="submit"
                                disabled={creatingSettlement}
                                style={{
                                    ...styles.primaryButton,
                                    opacity: creatingSettlement ? 0.6 : 1
                                }}
                            >
                                {creatingSettlement
                                    ? 'Creating...'
                                    : 'Create Settlement'}
                            </button>

                        </form>
                    )}
                </div>
            )}

            {/* SETTLEMENT SUMMARY */}
            {selectedEventId && (
                <div style={styles.summaryGrid}>

                    <div style={styles.summaryCard}>
                        <p style={styles.summaryLabel}>
                            Total Suggested Payments
                        </p>

                        <h2 style={styles.summaryAmount}>
                            {formatCurrency(totalSettlementAmount)}
                        </h2>
                    </div>

                    <div style={styles.summaryCard}>
                        <p style={styles.summaryLabel}>
                            Total Transactions
                        </p>

                        <h2 style={styles.transactionCount}>
                            {settlements.length}
                        </h2>
                    </div>

                </div>
            )}

            {/* LOADING */}
            {settlementsLoading && (
                <div style={styles.messageCard}>
                    Loading settlement suggestions...
                </div>
            )}

            {/* SETTLEMENT SUGGESTIONS */}
            {!settlementsLoading && settlements.length > 0 && (
                <div style={styles.settlementSection}>

                    <h2 style={styles.sectionHeading}>
                        Suggested Settlements
                    </h2>

                    <p style={styles.sectionDescription}>
                        Follow these suggested payments to settle
                        outstanding event balances.
                    </p>

                    <div style={styles.cardsGrid}>

                        {settlements.map((settlement, index) => (
                            <div
                                key={`${settlement.fromUserId}-${settlement.toUserId}-${index}`}
                                style={styles.settlementCard}
                            >

                                <div style={styles.cardHeader}>
                                    <span style={styles.transactionLabel}>
                                        PAYMENT {index + 1}
                                    </span>

                                    <span style={styles.pendingBadge}>
                                        Suggested
                                    </span>
                                </div>

                                {/* PAYER AND RECEIVER */}
                                <div style={styles.paymentFlow}>

                                    <div style={styles.person}>
                                        <div style={styles.avatar}>
                                            {settlement.fromUserName
                                                ?.charAt(0)
                                                ?.toUpperCase() || '?'}
                                        </div>

                                        <div>
                                            <p style={styles.personLabel}>
                                                FROM
                                            </p>

                                            <h3 style={styles.personName}>
                                                {settlement.fromUserName}
                                            </h3>

                                            <p style={styles.personRole}>
                                                Pays money
                                            </p>
                                        </div>
                                    </div>

                                    <div style={styles.arrow}>→</div>

                                    <div style={styles.person}>
                                        <div style={styles.avatarReceiver}>
                                            {settlement.toUserName
                                                ?.charAt(0)
                                                ?.toUpperCase() || '?'}
                                        </div>

                                        <div>
                                            <p style={styles.personLabel}>
                                                TO
                                            </p>

                                            <h3 style={styles.personName}>
                                                {settlement.toUserName}
                                            </h3>

                                            <p style={styles.personRole}>
                                                Receives money
                                            </p>
                                        </div>
                                    </div>

                                </div>

                                {/* AMOUNT */}
                                <div style={styles.amountSection}>
                                    <p style={styles.amountLabel}>
                                        Settlement Amount
                                    </p>

                                    <h2 style={styles.amount}>
                                        {formatCurrency(settlement.amount)}
                                    </h2>
                                </div>

                            </div>
                        ))}

                    </div>
                </div>
            )}

            {/* SAVED SETTLEMENT RECORDS */}
            {selectedEventId && (
                <div style={styles.recordsSection}>
                    <h2 style={styles.sectionHeading}>
                        Saved Settlement Records
                    </h2>

                    <p style={styles.sectionDescription}>
                        Track payments that have been recorded for this event.
                    </p>

                    {savedSettlementsLoading ? (
                        <div style={styles.messageCard}>
                            Loading saved settlement records...
                        </div>
                    ) : savedSettlements.length === 0 ? (
                        <div style={styles.messageCard}>
                            No saved settlement records yet.
                            Create a settlement to see it here.
                        </div>
                    ) : (
                        <div style={styles.recordsGrid}>
                            {savedSettlements.map((record) => {
                                const isCompleted =
                                    String(record.status).toUpperCase() === 'COMPLETED'

                                return (
                                    <div
                                        key={record.id}
                                        style={styles.recordCard}
                                    >
                                        <div style={styles.recordHeader}>
                                            <span style={styles.transactionLabel}>
                                                SETTLEMENT #{record.id}
                                            </span>

                                            <span
                                                style={
                                                    isCompleted
                                                        ? styles.completedBadge
                                                        : styles.pendingBadge
                                                }
                                            >
                                                {record.status || 'PENDING'}
                                            </span>
                                        </div>

                                        <div style={styles.paymentFlow}>
                                            <div style={styles.person}>
                                                <div style={styles.avatar}>
                                                    {(record.fromUserName || '?')
                                                        .charAt(0)
                                                        .toUpperCase()}
                                                </div>

                                                <div>
                                                    <p style={styles.personLabel}>
                                                        PAYER
                                                    </p>

                                                    <h3 style={styles.personName}>
                                                        {record.fromUserName || 'Unknown'}
                                                    </h3>
                                                </div>
                                            </div>

                                            <div style={styles.arrow}>→</div>

                                            <div style={styles.person}>
                                                <div style={styles.avatarReceiver}>
                                                    {(record.toUserName || '?')
                                                        .charAt(0)
                                                        .toUpperCase()}
                                                </div>

                                                <div>
                                                    <p style={styles.personLabel}>
                                                        RECEIVER
                                                    </p>

                                                    <h3 style={styles.personName}>
                                                        {record.toUserName || 'Unknown'}
                                                    </h3>
                                                </div>
                                            </div>
                                        </div>

                                        <div style={styles.amountSection}>
                                            <p style={styles.amountLabel}>
                                                Settlement Amount
                                            </p>

                                            <h2 style={styles.amount}>
                                                {formatCurrency(record.amount)}
                                            </h2>
                                        </div>

                                        <div style={styles.recordDates}>
                                            <p>
                                                <strong>Created:</strong>{' '}
                                                {record.createdAt
                                                    ? new Date(record.createdAt).toLocaleString('en-IN')
                                                    : '—'}
                                            </p>

                                            <p>
                                                <strong>Completed:</strong>{' '}
                                                {record.completedAt
                                                    ? new Date(record.completedAt).toLocaleString('en-IN')
                                                    : 'Not completed'}
                                            </p>
                                        </div>

                                        <div style={styles.recordActions}>
                                            {!isCompleted && (
                                                <button
                                                    type="button"
                                                    style={styles.completeButton}
                                                    disabled={updatingSettlementId === record.id}
                                                    onClick={() =>
                                                        handleCompleteSettlement(record.id)
                                                    }
                                                >
                                                    {updatingSettlementId === record.id
                                                        ? 'Updating...'
                                                        : 'Mark Completed'}
                                                </button>
                                            )}

                                            <button
                                                type="button"
                                                style={styles.deleteButton}
                                                disabled={deletingSettlementId === record.id}
                                                onClick={() =>
                                                    handleDeleteSettlement(record.id)
                                                }
                                            >
                                                {deletingSettlementId === record.id
                                                    ? 'Deleting...'
                                                    : 'Delete'}
                                            </button>
                                        </div>
                                    </div>
                                )
                            })}
                        </div>
                    )}
                </div>
            )}

            {/* EMPTY STATE */}
            {!settlementsLoading &&
                selectedEventId &&
                settlements.length === 0 &&
                !errorMessage && (
                    <div style={styles.emptyCard}>

                        <div style={styles.emptyIcon}>✓</div>

                        <h2 style={styles.emptyHeading}>
                            Everyone is Settled!
                        </h2>

                        <p style={styles.emptyText}>
                            There are no outstanding payment suggestions
                            for this event.
                        </p>

                    </div>
                )}

        </div>
    )
}

// COMPONENT STYLES
const styles = {
    container: {
        width: '100%',
        padding: '25px',
        boxSizing: 'border-box'
    },

    header: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '25px'
    },

    heading: {
        fontSize: '28px',
        marginBottom: '8px',
        color: '#1e293b'
    },

    subtitle: {
        color: '#64748b',
        margin: 0
    },

    section: {
        backgroundColor: '#ffffff',
        padding: '20px',
        borderRadius: '10px',
        marginBottom: '25px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    formSection: {
        backgroundColor: '#ffffff',
        padding: '25px',
        borderRadius: '12px',
        marginBottom: '25px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    label: {
        display: 'block',
        fontWeight: '600',
        marginBottom: '10px',
        color: '#334155'
    },

    select: {
        width: '100%',
        maxWidth: '400px',
        padding: '12px',
        border: '1px solid #cbd5e1',
        borderRadius: '6px',
        fontSize: '15px',
        backgroundColor: '#ffffff'
    },

    input: {
        width: '100%',
        maxWidth: '400px',
        padding: '12px',
        border: '1px solid #cbd5e1',
        borderRadius: '6px',
        fontSize: '15px',
        boxSizing: 'border-box'
    },

    formGrid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
        gap: '20px',
        marginBottom: '20px'
    },

    primaryButton: {
        backgroundColor: '#2563eb',
        color: '#ffffff',
        padding: '12px 22px',
        border: 'none',
        borderRadius: '7px',
        fontSize: '15px',
        fontWeight: '600',
        cursor: 'pointer'
    },

    success: {
        backgroundColor: '#dcfce7',
        color: '#15803d',
        padding: '12px',
        borderRadius: '6px',
        marginBottom: '20px'
    },

    error: {
        backgroundColor: '#fee2e2',
        color: '#b91c1c',
        padding: '12px',
        borderRadius: '6px',
        marginBottom: '20px'
    },

    summaryGrid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
        gap: '20px',
        marginBottom: '30px'
    },

    summaryCard: {
        backgroundColor: '#ffffff',
        padding: '22px',
        borderRadius: '10px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    summaryLabel: {
        color: '#64748b',
        marginBottom: '10px'
    },

    summaryAmount: {
        color: '#2563eb',
        fontSize: '28px',
        margin: 0
    },

    transactionCount: {
        color: '#15803d',
        fontSize: '28px',
        margin: 0
    },

    settlementSection: {
        marginTop: '30px'
    },

    sectionHeading: {
        color: '#1e293b',
        marginBottom: '8px'
    },

    sectionDescription: {
        color: '#64748b',
        marginBottom: '20px'
    },

    cardsGrid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))',
        gap: '20px'
    },

    settlementCard: {
        backgroundColor: '#ffffff',
        padding: '22px',
        borderRadius: '12px',
        boxShadow: '0 3px 10px rgba(0,0,0,0.07)',
        border: '1px solid #e2e8f0'
    },

    cardHeader: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '25px'
    },

    transactionLabel: {
        color: '#64748b',
        fontSize: '12px',
        fontWeight: '700',
        letterSpacing: '1px'
    },

    pendingBadge: {
        backgroundColor: '#fef3c7',
        color: '#92400e',
        padding: '6px 12px',
        borderRadius: '20px',
        fontSize: '12px',
        fontWeight: '600'
    },

    paymentFlow: {
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        gap: '10px',
        flexWrap: 'wrap'
    },

    person: {
        display: 'flex',
        alignItems: 'center',
        gap: '10px',
        flex: '1',
        minWidth: '110px'
    },

    avatar: {
        width: '42px',
        height: '42px',
        minWidth: '42px',
        borderRadius: '50%',
        backgroundColor: '#fee2e2',
        color: '#b91c1c',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        fontSize: '18px',
        fontWeight: '700'
    },

    avatarReceiver: {
        width: '42px',
        height: '42px',
        minWidth: '42px',
        borderRadius: '50%',
        backgroundColor: '#dcfce7',
        color: '#15803d',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        fontSize: '18px',
        fontWeight: '700'
    },

    personLabel: {
        fontSize: '11px',
        color: '#94a3b8',
        fontWeight: '700',
        margin: '0 0 5px'
    },

    personName: {
        fontSize: '14px',
        color: '#1e293b',
        margin: '0 0 4px'
    },

    personRole: {
        fontSize: '11px',
        color: '#64748b',
        margin: 0
    },

    arrow: {
        fontSize: '24px',
        color: '#2563eb',
        fontWeight: '700'
    },

    amountSection: {
        marginTop: '25px',
        padding: '15px',
        backgroundColor: '#f8fafc',
        borderRadius: '8px',
        textAlign: 'center'
    },

    amountLabel: {
        color: '#64748b',
        fontSize: '13px',
        marginBottom: '8px'
    },

    amount: {
        color: '#15803d',
        fontSize: '26px',
        margin: 0
    },

    emptyCard: {
        backgroundColor: '#ffffff',
        padding: '45px 25px',
        borderRadius: '12px',
        textAlign: 'center',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    emptyIcon: {
        width: '55px',
        height: '55px',
        margin: '0 auto 15px',
        borderRadius: '50%',
        backgroundColor: '#dcfce7',
        color: '#15803d',
        fontSize: '30px',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center'
    },

    emptyHeading: {
        color: '#15803d',
        marginBottom: '10px'
    },

    emptyText: {
        color: '#64748b',
        maxWidth: '450px',
        margin: '0 auto',
        lineHeight: '1.6'
    },

    // Saved settlement record styles
    recordsSection: {
        marginTop: '35px'
    },

    recordsGrid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))',
        gap: '20px'
    },

    recordCard: {
        backgroundColor: '#ffffff',
        padding: '22px',
        borderRadius: '12px',
        border: '1px solid #e2e8f0',
        boxShadow: '0 3px 10px rgba(0,0,0,0.07)'
    },

    recordHeader: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        gap: '10px',
        marginBottom: '22px'
    },

    completedBadge: {
        backgroundColor: '#dcfce7',
        color: '#15803d',
        padding: '6px 12px',
        borderRadius: '20px',
        fontSize: '12px',
        fontWeight: '600'
    },

    recordDates: {
        marginTop: '18px',
        color: '#64748b',
        fontSize: '13px',
        lineHeight: '1.5'
    },

    recordActions: {
        display: 'flex',
        flexWrap: 'wrap',
        gap: '10px',
        marginTop: '18px'
    },

    completeButton: {
        backgroundColor: '#15803d',
        color: '#ffffff',
        padding: '10px 14px',
        border: 'none',
        borderRadius: '6px',
        cursor: 'pointer',
        fontWeight: '600'
    },

    deleteButton: {
        backgroundColor: '#dc2626',
        color: '#ffffff',
        padding: '10px 14px',
        border: 'none',
        borderRadius: '6px',
        cursor: 'pointer',
        fontWeight: '600'
    },

    messageCard: {
        backgroundColor: '#ffffff',
        padding: '25px',
        borderRadius: '10px',
        textAlign: 'center',
        color: '#64748b'
    }
}

export default Settlements