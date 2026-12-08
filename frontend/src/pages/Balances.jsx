import { useEffect, useState } from 'react'
import api from '../services/api'

function Balances() {

    // Store events
    const [events, setEvents] = useState([])

    // Store selected event
    const [selectedEventId, setSelectedEventId] = useState('')

    // Store event balance details
    const [eventBalance, setEventBalance] = useState(null)

    // Store individual user balance
    const [selectedUserBalance, setSelectedUserBalance] = useState(null)

    // Loading states
    const [eventsLoading, setEventsLoading] = useState(true)
    const [balanceLoading, setBalanceLoading] = useState(false)
    const [userBalanceLoading, setUserBalanceLoading] = useState(false)

    // Error message
    const [errorMessage, setErrorMessage] = useState('')


    // STEP 1: Fetch all events
    useEffect(() => {

        let isMounted = true

        const loadEvents = async () => {

            try {

                setEventsLoading(true)

                const response = await api.get('/events')

                if (!isMounted) return

                const eventList = response.data || []

                setEvents(eventList)

                if (eventList.length > 0) {
                    setSelectedEventId(String(eventList[0].id))
                }

            } catch (error) {

                if (!isMounted) return

                setErrorMessage(
                    error.response?.data?.message ||
                    'Failed to load events.'
                )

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


    // STEP 2: Fetch balances whenever selected event changes
    useEffect(() => {

        if (!selectedEventId) return

        let isMounted = true

        const loadEventBalances = async () => {

            try {

                setBalanceLoading(true)
                setErrorMessage('')
                setEventBalance(null)
                setSelectedUserBalance(null)

                const response = await api.get(
                    `/events/${selectedEventId}/balances`
                )

                if (isMounted) {
                    setEventBalance(response.data)
                }

            } catch (error) {

                if (isMounted) {

                    setErrorMessage(
                        error.response?.data?.message ||
                        'Failed to load event balances.'
                    )

                }

            } finally {

                if (isMounted) {
                    setBalanceLoading(false)
                }

            }

        }

        loadEventBalances()

        return () => {
            isMounted = false
        }

    }, [selectedEventId])


    // STEP 3: Handle event selection
    const handleEventChange = (event) => {

        setSelectedEventId(event.target.value)

    }


    // STEP 4: Fetch individual user balance
    const handleViewUserBalance = async (userId) => {

        try {

            setUserBalanceLoading(true)
            setErrorMessage('')
            setSelectedUserBalance(null)

            const response = await api.get(
                `/events/${selectedEventId}/balances/users/${userId}`
            )

            setSelectedUserBalance(response.data)

        } catch (error) {

            setErrorMessage(
                error.response?.data?.message ||
                'Failed to load member balance.'
            )

        } finally {

            setUserBalanceLoading(false)

        }

    }


    // STEP 5: Format amount in Indian currency
    const formatCurrency = (amount) => {

        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR'
        }).format(amount || 0)

    }


    // STEP 6: Display status with appropriate styling
    const getStatusStyle = (status) => {

        switch (status) {

            case 'GETS_BACK':
                return {
                    color: '#15803d',
                    backgroundColor: '#dcfce7'
                }

            case 'OWES':
                return {
                    color: '#b91c1c',
                    backgroundColor: '#fee2e2'
                }

            case 'SETTLED':
                return {
                    color: '#1d4ed8',
                    backgroundColor: '#dbeafe'
                }

            default:
                return {
                    color: '#374151',
                    backgroundColor: '#f3f4f6'
                }

        }

    }


    // STEP 7: Display status text
    const getStatusText = (status) => {

        switch (status) {

            case 'GETS_BACK':
                return 'Gets Back'

            case 'OWES':
                return 'Owes'

            case 'SETTLED':
                return 'Settled'

            default:
                return status

        }

    }


    return (

        <div style={styles.container}>

            <h1 style={styles.heading}>Team Balances</h1>

            <p style={styles.subtitle}>
                Track expenses and outstanding balances among event members.
            </p>


            {/* EVENT SELECTION */}

            <div style={styles.section}>

                <label style={styles.label}>
                    Select Event
                </label>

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

                            <option
                                key={event.id}
                                value={event.id}
                            >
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


            {/* LOADING BALANCES */}

            {balanceLoading && (

                <p style={styles.message}>
                    Loading event balances...
                </p>

            )}


            {/* EVENT BALANCE DETAILS */}

            {eventBalance && !balanceLoading && (

                <>

                    {/* EVENT SUMMARY */}

                    <div style={styles.summaryCard}>

                        <h2>{eventBalance.eventName}</h2>

                        <p style={styles.summaryLabel}>
                            Total Event Expenses
                        </p>

                        <h1 style={styles.totalAmount}>
                            {formatCurrency(eventBalance.totalExpenseAmount)}
                        </h1>

                        <p>
                            Total Members: {eventBalance.memberBalances?.length || 0}
                        </p>

                    </div>


                    {/* MEMBER BALANCE TABLE */}

                    <div style={styles.section}>

                        <h2 style={styles.sectionHeading}>
                            Member Balances
                        </h2>

                        {eventBalance.memberBalances?.length > 0 ? (

                            <div style={styles.tableWrapper}>

                                <table style={styles.table}>

                                    <thead>

                                        <tr>

                                            <th style={styles.th}>Member</th>

                                            <th style={styles.th}>Total Paid</th>

                                            <th style={styles.th}>Total Share</th>

                                            <th style={styles.th}>Net Balance</th>

                                            <th style={styles.th}>Status</th>

                                            <th style={styles.th}>Action</th>

                                        </tr>

                                    </thead>

                                    <tbody>

                                        {eventBalance.memberBalances.map((member) => (

                                            <tr key={member.userId}>

                                                <td style={styles.td}>
                                                    {member.userName}
                                                </td>

                                                <td style={styles.td}>
                                                    {formatCurrency(member.totalPaid)}
                                                </td>

                                                <td style={styles.td}>
                                                    {formatCurrency(member.totalShare)}
                                                </td>

                                                <td style={styles.td}>
                                                    {formatCurrency(member.netBalance)}
                                                </td>

                                                <td style={styles.td}>

                                                    <span
                                                        style={{
                                                            ...styles.status,
                                                            ...getStatusStyle(member.status)
                                                        }}
                                                    >
                                                        {getStatusText(member.status)}
                                                    </span>

                                                </td>

                                                <td style={styles.td}>

                                                    <button
                                                        style={styles.button}
                                                        onClick={() =>
                                                            handleViewUserBalance(member.userId)
                                                        }
                                                    >
                                                        View Details
                                                    </button>

                                                </td>

                                            </tr>

                                        ))}

                                    </tbody>

                                </table>

                            </div>

                        ) : (

                            <p>No member balances available.</p>

                        )}

                    </div>


                    {/* INDIVIDUAL MEMBER BALANCE */}

                    {userBalanceLoading && (

                        <p style={styles.message}>
                            Loading member balance...
                        </p>

                    )}

                    {selectedUserBalance && !userBalanceLoading && (

                        <div style={styles.detailCard}>

                            <h2>
                                {selectedUserBalance.userName}'s Balance Details
                            </h2>

                            <div style={styles.detailGrid}>

                                <div>
                                    <p style={styles.detailLabel}>Total Paid</p>
                                    <h3>
                                        {formatCurrency(selectedUserBalance.totalPaid)}
                                    </h3>
                                </div>

                                <div>
                                    <p style={styles.detailLabel}>Total Share</p>
                                    <h3>
                                        {formatCurrency(selectedUserBalance.totalShare)}
                                    </h3>
                                </div>

                                <div>
                                    <p style={styles.detailLabel}>Net Balance</p>
                                    <h3>
                                        {formatCurrency(selectedUserBalance.netBalance)}
                                    </h3>
                                </div>

                                <div>
                                    <p style={styles.detailLabel}>Status</p>

                                    <span
                                        style={{
                                            ...styles.status,
                                            ...getStatusStyle(selectedUserBalance.status)
                                        }}
                                    >
                                        {getStatusText(selectedUserBalance.status)}
                                    </span>

                                </div>

                            </div>

                        </div>

                    )}

                </>

            )}

        </div>

    )

}


// COMPONENT STYLES

const styles = {

    container: {
        padding: '25px',
        width: '100%'
    },

    heading: {
        fontSize: '28px',
        marginBottom: '8px'
    },

    subtitle: {
        color: '#64748b',
        marginBottom: '25px'
    },

    section: {
        backgroundColor: '#ffffff',
        padding: '20px',
        borderRadius: '10px',
        marginBottom: '25px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)',
        overflowX: 'auto'
    },

    label: {
        display: 'block',
        fontWeight: '600',
        marginBottom: '10px'
    },

    select: {
        width: '100%',
        maxWidth: '400px',
        padding: '12px',
        border: '1px solid #cbd5e1',
        borderRadius: '6px',
        fontSize: '15px'
    },

    summaryCard: {
        backgroundColor: '#ffffff',
        padding: '25px',
        borderRadius: '10px',
        marginBottom: '25px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    summaryLabel: {
        color: '#64748b',
        marginBottom: '5px'
    },

    totalAmount: {
        color: '#2563eb',
        fontSize: '32px',
        margin: '10px 0'
    },

    sectionHeading: {
        marginBottom: '20px'
    },

    tableWrapper: {
        width: '100%',
        overflowX: 'auto'
    },

    table: {
        width: '100%',
        borderCollapse: 'collapse',
        minWidth: '750px'
    },

    th: {
        textAlign: 'left',
        padding: '14px',
        backgroundColor: '#f1f5f9',
        borderBottom: '1px solid #e2e8f0',
        whiteSpace: 'nowrap'
    },

    td: {
        padding: '14px',
        borderBottom: '1px solid #e2e8f0',
        whiteSpace: 'nowrap'
    },

    status: {
        padding: '6px 12px',
        borderRadius: '20px',
        fontSize: '12px',
        fontWeight: '600',
        display: 'inline-block'
    },

    button: {
        padding: '8px 12px',
        backgroundColor: '#2563eb',
        color: '#ffffff',
        border: 'none',
        borderRadius: '5px',
        cursor: 'pointer'
    },

    detailCard: {
        backgroundColor: '#ffffff',
        padding: '25px',
        borderRadius: '10px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.06)'
    },

    detailGrid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))',
        gap: '20px',
        marginTop: '20px'
    },

    detailLabel: {
        color: '#64748b',
        marginBottom: '8px'
    },

    error: {
        backgroundColor: '#fee2e2',
        color: '#b91c1c',
        padding: '12px',
        borderRadius: '6px',
        marginBottom: '20px'
    },

    message: {
        color: '#64748b',
        padding: '15px'
    }

}


export default Balances