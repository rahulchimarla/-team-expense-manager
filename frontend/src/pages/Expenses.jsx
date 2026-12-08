import { useEffect, useState } from 'react'

import api from '../services/api'



function Expenses() {



    // ==========================================

    // EXPENSE STATES

    // ==========================================



    const [expenses, setExpenses] = useState([])

    const [events, setEvents] = useState([])

    const [members, setMembers] = useState([])

    // FILTER AND PAGINATION STATES
    const [searchTerm, setSearchTerm] = useState('')
    const [categoryFilter, setCategoryFilter] = useState('ALL')
    const [eventFilter, setEventFilter] = useState('ALL')
    const [currentPage, setCurrentPage] = useState(1)
    const [itemsPerPage, setItemsPerPage] = useState(5)



    const [loading, setLoading] = useState(true)

    const [formLoading, setFormLoading] = useState(false)

    const [detailsLoading, setDetailsLoading] = useState(false)

    const [deleteLoading, setDeleteLoading] = useState(false)



    const [errorMessage, setErrorMessage] = useState('')

    const [successMessage, setSuccessMessage] = useState('')



    const [showForm, setShowForm] = useState(false)

    const [editingExpenseId, setEditingExpenseId] = useState(null)

    const [selectedExpense, setSelectedExpense] = useState(null)



    const [formData, setFormData] = useState({

        description: '',

        amount: '',

        category: '',

        expenseDate: new Date().toISOString().split('T')[0],

        eventId: '',

        paidById: ''

    })



    // ==========================================

    // EXPENSE SPLIT STATES

    // ==========================================



    const [splitExpense, setSplitExpense] = useState(null)

    const [splitMembers, setSplitMembers] = useState([])

    const [expenseSplits, setExpenseSplits] = useState([])



    const [selectedUserIds, setSelectedUserIds] = useState([])

    const [customAmounts, setCustomAmounts] = useState({})



    const [splitLoading, setSplitLoading] = useState(false)

    const [splitSaving, setSplitSaving] = useState(false)

    const [splitDeleting, setSplitDeleting] = useState(false)



    const [showSplitPanel, setShowSplitPanel] = useState(false)



    // ==========================================

    // COMMON METHODS

    // ==========================================



    const formatAmount = (amount) => {

        return new Intl.NumberFormat('en-IN', {

            style: 'currency',

            currency: 'INR'

        }).format(amount ?? 0)

    }



    const getErrorMessage = (error, fallback) => {

        const data = error.response?.data



        if (typeof data === 'string') {

            return data

        }



        return data?.message || data?.error || fallback

    }



    const getMemberId = (member) => {

        return member.userId ?? member.id

    }



    const getMemberName = (member) => {

        return member.fullName ??

            member.userName ??

            member.name ??

            member.email ??

            `User ${getMemberId(member)}`

    }



    // ==========================================

    // LOAD EXPENSES

    // ==========================================



    const loadExpenses = async () => {

        try {

            const response = await api.get('/expenses')

            setExpenses(response.data)

        } catch (error) {

            setErrorMessage(

                getErrorMessage(error, 'Unable to load expenses.')

            )

        }

    }



    // ==========================================
    // STEP 88 - FILTERING AND PAGINATION
    // ==========================================

    const filteredExpenses = expenses.filter(expense => {
        const search = searchTerm.trim().toLowerCase()

        const matchesSearch =
            (expense.description || '').toLowerCase().includes(search) ||
            (expense.category || '').toLowerCase().includes(search) ||
            (expense.eventName || '').toLowerCase().includes(search) ||
            (expense.paidByName || '').toLowerCase().includes(search)

        const matchesCategory =
            categoryFilter === 'ALL' ||
            (expense.category || '').toUpperCase() === categoryFilter

        const matchesEvent =
            eventFilter === 'ALL' ||
            String(expense.eventId) === eventFilter

        return matchesSearch && matchesCategory && matchesEvent
    })

    const totalPages = Math.max(1, Math.ceil(filteredExpenses.length / itemsPerPage))

    // Keep the displayed page within the available range without
    // calling setState from an effect.
    const safeCurrentPage = Math.min(currentPage, totalPages)
    const startIndex = (safeCurrentPage - 1) * itemsPerPage
    const paginatedExpenses = filteredExpenses.slice(startIndex, startIndex + itemsPerPage)

    useEffect(() => {



        let isMounted = true



        const loadPageData = async () => {

            try {



                const [expenseResponse, eventResponse] = await Promise.all([

                    api.get('/expenses'),

                    api.get('/events')

                ])



                if (isMounted) {

                    setExpenses(expenseResponse.data)

                    setEvents(eventResponse.data)

                    setErrorMessage('')

                }



            } catch (error) {



                if (isMounted) {

                    setErrorMessage(

                        getErrorMessage(error, 'Unable to load page data.')

                    )

                }



            } finally {



                if (isMounted) {

                    setLoading(false)

                }

            }

        }



        loadPageData()



        return () => {

            isMounted = false

        }



    }, [])



    // ==========================================

    // ADD / EDIT EXPENSE

    // ==========================================



    const handleEventChange = async (event) => {



        const eventId = event.target.value



        setFormData({

            ...formData,

            eventId,

            paidById: ''

        })



        setMembers([])



        if (!eventId) {

            return

        }



        try {



            const response = await api.get(

                `/events/${eventId}/members`

            )



            setMembers(response.data)



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to load event members.')

            )

        }

    }



    const handleChange = (event) => {



        const { name, value } = event.target



        setFormData({

            ...formData,

            [name]: value

        })

    }



    const handleSubmit = async (event) => {



        event.preventDefault()



        setErrorMessage('')

        setSuccessMessage('')



        if (

            !formData.description.trim() ||

            !formData.amount ||

            !formData.category ||

            !formData.expenseDate ||

            !formData.eventId ||

            !formData.paidById

        ) {

            setErrorMessage('Please fill in all fields.')

            return

        }



        if (Number(formData.amount) <= 0) {

            setErrorMessage('Amount must be greater than zero.')

            return

        }



        const expenseData = {

            description: formData.description.trim(),

            amount: Number(formData.amount),

            category: formData.category.trim().toUpperCase(),

            expenseDate: formData.expenseDate,

            eventId: Number(formData.eventId),

            paidById: Number(formData.paidById)

        }



        try {



            setFormLoading(true)



            if (editingExpenseId) {



                await api.put(

                    `/expenses/${editingExpenseId}`,

                    expenseData

                )



                setSuccessMessage('Expense updated successfully!')



            } else {



                await api.post('/expenses', expenseData)



                setSuccessMessage('Expense added successfully!')

            }



            resetExpenseForm()

            await loadExpenses()



        } catch (error) {



            setErrorMessage(

                getErrorMessage(

                    error,

                    editingExpenseId

                        ? 'Unable to update expense.'

                        : 'Unable to create expense.'

                )

            )



        } finally {



            setFormLoading(false)

        }

    }



    const handleEditExpense = async (expenseId) => {



        try {



            setErrorMessage('')

            setSuccessMessage('')



            const response = await api.get(`/expenses/${expenseId}`)

            const expense = response.data



            const memberResponse = await api.get(

                `/events/${expense.eventId}/members`

            )



            setMembers(memberResponse.data)



            setFormData({

                description: expense.description ?? '',

                amount: expense.amount ?? '',

                category: expense.category ?? '',

                expenseDate: expense.expenseDate ?? '',

                eventId: String(expense.eventId ?? ''),

                paidById: String(expense.paidById ?? '')

            })



            setEditingExpenseId(expenseId)

            setSelectedExpense(null)

            setShowForm(true)



            window.scrollTo({

                top: 0,

                behavior: 'smooth'

            })



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to load expense for editing.')

            )

        }

    }



    const resetExpenseForm = () => {



        setFormData({

            description: '',

            amount: '',

            category: '',

            expenseDate: new Date().toISOString().split('T')[0],

            eventId: '',

            paidById: ''

        })



        setMembers([])

        setEditingExpenseId(null)

        setShowForm(false)

    }



    // ==========================================

    // DELETE EXPENSE

    // ==========================================



    const handleDeleteExpense = async (expense) => {



        const confirmed = window.confirm(

            `Are you sure you want to delete "${expense.description}"?`

        )



        if (!confirmed) {

            return

        }



        try {



            setErrorMessage('')

            setSuccessMessage('')

            setDeleteLoading(true)



            await api.delete(`/expenses/${expense.id}`)



            setSuccessMessage('Expense deleted successfully!')



            if (selectedExpense?.id === expense.id) {

                setSelectedExpense(null)

            }



            if (splitExpense?.id === expense.id) {

                closeSplitPanel()

            }



            if (editingExpenseId === expense.id) {

                resetExpenseForm()

            }



            await loadExpenses()



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to delete expense.')

            )



        } finally {



            setDeleteLoading(false)

        }

    }



    // ==========================================

    // VIEW EXPENSE DETAILS

    // ==========================================



    const handleViewExpense = async (expenseId) => {



        try {



            setErrorMessage('')

            setSuccessMessage('')

            setDetailsLoading(true)



            const response = await api.get(`/expenses/${expenseId}`)



            setSelectedExpense(response.data)



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to load expense details.')

            )



        } finally {



            setDetailsLoading(false)

        }

    }



    // ==========================================

    // STEP 79.1

    // SELECT EXPENSE AND LOAD SPLITS

    // ==========================================



    const handleOpenSplitPanel = async (expense) => {



        try {



            setErrorMessage('')

            setSuccessMessage('')



            setSplitLoading(true)

            setShowSplitPanel(true)



            setSplitExpense(expense)

            setExpenseSplits([])

            setSplitMembers([])

            setSelectedUserIds([])

            setCustomAmounts({})



            // Load event members

            const memberResponse = await api.get(

                `/events/${expense.eventId}/members`

            )



            // Load existing expense splits

            const splitResponse = await api.get(

                `/expenses/${expense.id}/splits`

            )



            const loadedMembers = memberResponse.data

            const loadedSplits = splitResponse.data



            setSplitMembers(loadedMembers)

            setExpenseSplits(loadedSplits)



            // Preselect existing participants

            const existingUserIds = loadedSplits.map(

                split => Number(split.userId)

            )



            setSelectedUserIds(existingUserIds)



            // Prepare custom amounts

            const amountMap = {}



            loadedSplits.forEach(split => {



                amountMap[split.userId] = String(

                    split.shareAmount

                )

            })



            setCustomAmounts(amountMap)



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to load expense splits.')

            )



        } finally {



            setSplitLoading(false)

        }

    }



    // ==========================================

    // CLOSE SPLIT PANEL

    // ==========================================



    const closeSplitPanel = () => {



        setShowSplitPanel(false)



        setSplitExpense(null)

        setSplitMembers([])

        setExpenseSplits([])



        setSelectedUserIds([])

        setCustomAmounts({})

    }



    // ==========================================

    // PARTICIPANT SELECTION

    // ==========================================



    const handleParticipantSelection = (userId) => {



        setSelectedUserIds(previousIds => {



            const numericId = Number(userId)



            if (previousIds.includes(numericId)) {



                return previousIds.filter(

                    id => id !== numericId

                )

            }



            return [...previousIds, numericId]

        })

    }



    // ==========================================

    // CUSTOM AMOUNT INPUT

    // ==========================================



    const handleCustomAmountChange = (userId, value) => {



        setCustomAmounts(previousAmounts => ({

            ...previousAmounts,

            [userId]: value

        }))

    }



    // ==========================================

    // CALCULATE EQUAL SHARES

    // ==========================================



    const calculateEqualShares = () => {



        if (!splitExpense || selectedUserIds.length === 0) {

            throw new Error('Please select at least one participant.')

        }



        const totalPaise = Math.round(

            Number(splitExpense.amount) * 100

        )



        const participantCount = selectedUserIds.length



        if (totalPaise < participantCount) {

            throw new Error(

                'Expense amount must provide at least one paisa per participant.'

            )

        }



        const baseShare = Math.floor(

            totalPaise / participantCount

        )



        const remainingPaise = totalPaise % participantCount



        const participants = selectedUserIds.map((userId, index) => {



            const sharePaise = baseShare +

                (index < remainingPaise ? 1 : 0)



            const shareAmount = (sharePaise / 100).toFixed(2)



            return {

                userId: Number(userId),

                shareAmount: Number(shareAmount)

            }

        })



        return participants

    }



    // ==========================================

    // STEP 79.2

    // EQUAL EXPENSE SPLITTING

    // ==========================================



    const handleEqualSplit = async () => {



        try {



            setErrorMessage('')

            setSuccessMessage('')



            setSplitSaving(true)



            const participants = calculateEqualShares()



            const isAlreadySplit = expenseSplits.length > 0



            let response



            if (isAlreadySplit) {



                // Existing split: update equal shares

                response = await api.put(

                    `/expenses/${splitExpense.id}/splits`,

                    {

                        participants

                    }

                )



            } else {



                // New split: create equal shares

                response = await api.post(

                    `/expenses/${splitExpense.id}/split/equal`,

                    {

                        userIds: selectedUserIds

                    }

                )

            }



            setExpenseSplits(response.data)



            setSelectedUserIds(

                response.data.map(split => Number(split.userId))

            )



            const updatedAmounts = {}



            response.data.forEach(split => {

                updatedAmounts[split.userId] = String(split.shareAmount)

            })



            setCustomAmounts(updatedAmounts)



            setSuccessMessage(

                'Expense split equally successfully!'

            )



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, error.message || 'Unable to split expense.')

            )



        } finally {



            setSplitSaving(false)

        }

    }



    // ==========================================

    // VALIDATE CUSTOM SPLIT

    // ==========================================



    const prepareCustomParticipants = () => {



        if (selectedUserIds.length === 0) {

            throw new Error('Select at least one participant.')

        }



        const participants = selectedUserIds.map(userId => {



            const rawAmount = customAmounts[userId]



            if (

                rawAmount === undefined ||

                rawAmount === '' ||

                !Number.isFinite(Number(rawAmount))

            ) {

                throw new Error(

                    'Enter a valid amount for every selected participant.'

                )

            }



            if (!/^\d+(\.\d{1,2})?$/.test(String(rawAmount))) {

                throw new Error(

                    'Amounts must have at most two decimal places.'

                )

            }



            const shareAmount = Number(rawAmount)



            if (shareAmount <= 0) {

                throw new Error(

                    'Every share amount must be greater than zero.'

                )

            }



            return {

                userId: Number(userId),

                shareAmount

            }

        })



        const totalShare = participants.reduce(

            (total, participant) => total + Math.round(participant.shareAmount * 100),

            0

        )



        const expenseTotal = Math.round(

            Number(splitExpense.amount) * 100

        )



        if (totalShare !== expenseTotal) {

            throw new Error(

                `Total shares must equal ${formatAmount(splitExpense.amount)}. Current total: ${formatAmount(totalShare / 100)}`

            )

        }



        return participants

    }



    // ==========================================

    // STEP 79.3

    // CUSTOM EXPENSE SPLITTING

    // ==========================================



    const handleCustomSplit = async () => {



        try {



            setErrorMessage('')

            setSuccessMessage('')



            setSplitSaving(true)



            const participants = prepareCustomParticipants()



            let response



            if (expenseSplits.length > 0) {



                // Update existing split records

                response = await api.put(

                    `/expenses/${splitExpense.id}/splits`,

                    {

                        participants

                    }

                )



            } else {



                // Create new custom split records

                response = await api.post(

                    `/expenses/${splitExpense.id}/split/custom`,

                    {

                        participants

                    }

                )

            }



            setExpenseSplits(response.data)



            setSelectedUserIds(

                response.data.map(split => Number(split.userId))

            )



            const updatedAmounts = {}



            response.data.forEach(split => {

                updatedAmounts[split.userId] = String(split.shareAmount)

            })



            setCustomAmounts(updatedAmounts)



            setSuccessMessage(

                'Custom expense split saved successfully!'

            )



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, error.message || 'Unable to save custom split.')

            )



        } finally {



            setSplitSaving(false)

        }

    }



    // ==========================================

    // STEP 79.4

    // UPDATE EXPENSE SPLITS

    // ==========================================



    const handleUpdateSplits = async () => {



        try {



            setErrorMessage('')

            setSuccessMessage('')



            setSplitSaving(true)



            if (expenseSplits.length === 0) {

                throw new Error(

                    'No existing splits found. Create a split first.'

                )

            }



            const participants = prepareCustomParticipants()



            const response = await api.put(

                `/expenses/${splitExpense.id}/splits`,

                {

                    participants

                }

            )



            setExpenseSplits(response.data)



            setSelectedUserIds(

                response.data.map(split => Number(split.userId))

            )



            const updatedAmounts = {}



            response.data.forEach(split => {

                updatedAmounts[split.userId] = String(split.shareAmount)

            })



            setCustomAmounts(updatedAmounts)



            setSuccessMessage('Expense splits updated successfully!')



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, error.message || 'Unable to update splits.')

            )



        } finally {



            setSplitSaving(false)

        }

    }



    // ==========================================

    // STEP 79.5

    // DELETE ALL EXPENSE SPLITS

    // ==========================================



    const handleDeleteSplits = async () => {



        const confirmed = window.confirm(

            'Are you sure you want to delete all split records for this expense?'

        )



        if (!confirmed) {

            return

        }



        try {



            setErrorMessage('')

            setSuccessMessage('')



            setSplitDeleting(true)



            await api.delete(

                `/expenses/${splitExpense.id}/splits`

            )



            setExpenseSplits([])

            setSelectedUserIds([])

            setCustomAmounts({})



            setSuccessMessage(

                'All expense split records deleted successfully!'

            )



        } catch (error) {



            setErrorMessage(

                getErrorMessage(error, 'Unable to delete expense splits.')

            )



        } finally {



            setSplitDeleting(false)

        }

    }



    // ==========================================

    // RENDER UI

    // ==========================================



    return (



        <div className="expenses-page">



            <h1>Expenses Management</h1>



            <p>Track and manage your team expenses here.</p>



            {/* Expense Summary */}



            <div className="expenses-summary">



                <h2>Total Expenses</h2>



                <h3>{expenses.length}</h3>



            </div>



            {/* Expenses Heading */}



            <div className="expenses-heading-container">



                <h2 className="expenses-heading">

                    All Expenses

                </h2>



                <button

                    type="button"

                    className="add-expense-button"

                    onClick={() => {



                        setErrorMessage('')

                        setSuccessMessage('')



                        if (showForm) {



                            resetExpenseForm()



                        } else {



                            setEditingExpenseId(null)



                            setFormData({

                                description: '',

                                amount: '',

                                category: '',

                                expenseDate: new Date().toISOString().split('T')[0],

                                eventId: '',

                                paidById: ''

                            })



                            setMembers([])

                            setShowForm(true)

                        }

                    }}

                >

                    {showForm ? 'Close Form' : '+ Add Expense'}

                </button>



            </div>



            {/* Messages */}



            {errorMessage && (

                <p className="error-message">

                    {errorMessage}

                </p>

            )}



            {successMessage && (

                <p className="success-message">

                    {successMessage}

                </p>

            )}



            {/* Add / Edit Expense Form */}



            {showForm && (



                <div className="expense-form-container">



                    <h2>

                        {editingExpenseId

                            ? 'Edit Expense'

                            : 'Add New Expense'}

                    </h2>



                    <form onSubmit={handleSubmit}>



                        <div className="expense-form-group">



                            <label>Description</label>



                            <input

                                type="text"

                                name="description"

                                placeholder="Enter expense description"

                                value={formData.description}

                                onChange={handleChange}

                                maxLength="255"

                                required

                            />



                        </div>



                        <div className="expense-form-group">



                            <label>Amount (₹)</label>



                            <input

                                type="number"

                                name="amount"

                                placeholder="Enter amount"

                                value={formData.amount}

                                onChange={handleChange}

                                min="0.01"

                                step="0.01"

                                required

                            />



                        </div>



                        <div className="expense-form-group">



                            <label>Category</label>



                            <input

                                type="text"

                                name="category"

                                placeholder="Enter valid category"

                                value={formData.category}

                                onChange={handleChange}

                                required

                            />



                        </div>



                        <div className="expense-form-group">



                            <label>Expense Date</label>



                            <input

                                type="date"

                                name="expenseDate"

                                value={formData.expenseDate}

                                onChange={handleChange}

                                max={new Date().toISOString().split('T')[0]}

                                required

                            />



                        </div>



                        <div className="expense-form-group">



                            <label>Select Event</label>



                            <select

                                name="eventId"

                                value={formData.eventId}

                                onChange={handleEventChange}

                                required

                            >



                                <option value="">

                                    Select Event

                                </option>



                                {events.map(event => (



                                    <option

                                        key={event.id}

                                        value={event.id}

                                    >

                                        {event.eventName}

                                    </option>



                                ))}



                            </select>



                        </div>



                        <div className="expense-form-group">



                            <label>Paid By</label>



                            <select

                                name="paidById"

                                value={formData.paidById}

                                onChange={handleChange}

                                disabled={!formData.eventId || members.length === 0}

                                required

                            >



                                <option value="">

                                    Select Member

                                </option>



                                {members.map(member => (



                                    <option

                                        key={getMemberId(member)}

                                        value={getMemberId(member)}

                                    >

                                        {getMemberName(member)}

                                    </option>



                                ))}



                            </select>



                        </div>



                        <button

                            type="submit"

                            className="submit-expense-button"

                            disabled={formLoading}

                        >

                            {formLoading

                                ? 'Saving...'

                                : editingExpenseId

                                    ? 'Update Expense'

                                    : 'Add Expense'}

                        </button>



                        {editingExpenseId && (



                            <button

                                type="button"

                                className="cancel-edit-button"

                                onClick={resetExpenseForm}

                                disabled={formLoading}

                            >

                                Cancel

                            </button>



                        )}



                    </form>



                </div>



            )}



            {/* Loading Expenses */}



            {loading && (

                <p>Loading expenses...</p>

            )}



            {/* No Expenses */}



            {!loading && expenses.length === 0 && (



                <p>

                    No expenses found. Add your first expense!

                </p>



            )}



            {/* STEP 88 - EXPENSE FILTERS */}
            {!loading && expenses.length > 0 && (
                <div
                    className="expense-filters"
                    style={{ display: 'flex', flexWrap: 'wrap', gap: '12px', alignItems: 'center', margin: '20px 0' }}
                >
                    <input
                        type="search"
                        placeholder="Search description, category, event or payer..."
                        value={searchTerm}
                        onChange={event => {
                            setSearchTerm(event.target.value)
                            setCurrentPage(1)
                        }}
                        aria-label="Search expenses"
                        style={{ flex: '1 1 260px', minWidth: '220px', padding: '10px' }}
                    />

                    <select
                        value={categoryFilter}
                        onChange={event => {
                            setCategoryFilter(event.target.value)
                            setCurrentPage(1)
                        }}
                        aria-label="Filter by category"
                        style={{ padding: '10px', minWidth: '160px' }}
                    >
                        <option value="ALL">All Categories</option>
                        {[...new Set(expenses.map(expense => (expense.category || '').trim()).filter(Boolean))]
                            .sort()
                            .map(category => (
                                <option key={category} value={category.toUpperCase()}>
                                    {category}
                                </option>
                            ))}
                    </select>

                    <select
                        value={eventFilter}
                        onChange={event => {
                            setEventFilter(event.target.value)
                            setCurrentPage(1)
                        }}
                        aria-label="Filter by event"
                        style={{ padding: '10px', minWidth: '160px' }}
                    >
                        <option value="ALL">All Events</option>
                        {events.map(event => (
                            <option key={event.id} value={String(event.id)}>
                                {event.eventName}
                            </option>
                        ))}
                    </select>

                    <button
                        type="button"
                        onClick={() => {
                            setSearchTerm('')
                            setCategoryFilter('ALL')
                            setEventFilter('ALL')
                            setCurrentPage(1)
                        }}
                    >
                        Clear Filters
                    </button>
                </div>
            )}

            {/* Expenses Table */}



            {!loading && filteredExpenses.length > 0 && (



                <div className="expenses-table-container">



                    <table className="expenses-table">



                        <thead>



                            <tr>

                                <th>ID</th>

                                <th>Description</th>

                                <th>Amount</th>

                                <th>Category</th>

                                <th>Event</th>

                                <th>Paid By</th>

                                <th>Date</th>

                                <th>Actions</th>

                            </tr>



                        </thead>



                        <tbody>



                            {paginatedExpenses.map(expense => (



                                <tr key={expense.id}>



                                    <td>{expense.id}</td>



                                    <td>{expense.description}</td>



                                    <td className="expense-amount">

                                        {formatAmount(expense.amount)}

                                    </td>



                                    <td>{expense.category}</td>



                                    <td>{expense.eventName}</td>



                                    <td>{expense.paidByName}</td>



                                    <td>{expense.expenseDate}</td>



                                    <td>



                                        <button

                                            type="button"

                                            className="edit-expense-button"

                                            onClick={() => handleEditExpense(expense.id)}

                                        >

                                            Edit

                                        </button>



                                        <button

                                            type="button"

                                            className="view-expense-button"

                                            onClick={() => handleViewExpense(expense.id)}

                                        >

                                            View Details

                                        </button>



                                        <button

                                            type="button"

                                            className="delete-expense-button"

                                            onClick={() => handleDeleteExpense(expense)}

                                            disabled={deleteLoading}

                                        >

                                            {deleteLoading ? 'Deleting...' : 'Delete'}

                                        </button>



                                        {/* NEW SPLIT BUTTON */}



                                        <button

                                            type="button"

                                            className="view-expense-button"

                                            onClick={() => handleOpenSplitPanel(expense)}

                                        >

                                            Manage Splits

                                        </button>



                                    </td>



                                </tr>



                            ))}



                        </tbody>



                    </table>



                </div>



            )}



            {!loading && expenses.length > 0 && filteredExpenses.length === 0 && (
                <p className="no-expenses-message">
                    No expenses match your search or selected filters.
                </p>
            )}

            {/* EXPENSE PAGINATION */}
            {!loading && filteredExpenses.length > 0 && (
                <div
                    className="expense-pagination"
                    style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: '12px', marginTop: '18px' }}
                >
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        <label htmlFor="expenses-page-size">Rows per page:</label>
                        <select
                            id="expenses-page-size"
                            value={itemsPerPage}
                            onChange={event => {
                                setItemsPerPage(Number(event.target.value))
                                setCurrentPage(1)
                            }}
                        >
                            <option value={5}>5</option>
                            <option value={10}>10</option>
                            <option value={15}>15</option>
                        </select>
                    </div>

                    <span>
                        Showing {filteredExpenses.length === 0 ? 0 : startIndex + 1}-{Math.min(startIndex + itemsPerPage, filteredExpenses.length)}
                        {' '}of {filteredExpenses.length} expenses
                    </span>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        <button
                            type="button"
                            onClick={() => setCurrentPage(Math.max(1, safeCurrentPage - 1))}
                            disabled={safeCurrentPage === 1}
                        >
                            Previous
                        </button>
                        <span>Page {safeCurrentPage} of {totalPages}</span>
                        <button
                            type="button"
                            onClick={() => setCurrentPage(Math.min(totalPages, safeCurrentPage + 1))}
                            disabled={safeCurrentPage === totalPages}
                        >
                            Next
                        </button>
                    </div>
                </div>
            )}

            {/* ======================================

                   EXPENSE SPLITTING PANEL

               ====================================== */}



            {showSplitPanel && splitExpense && (



                <div

                    style={{

                        position: 'fixed',

                        inset: 0,

                        backgroundColor: 'rgba(0,0,0,0.6)',

                        display: 'flex',

                        alignItems: 'center',

                        justifyContent: 'center',

                        zIndex: 1100,

                        padding: '20px'

                    }}

                    onClick={closeSplitPanel}

                >



                    <div

                        style={{

                            backgroundColor: '#ffffff',

                            color: '#222222',

                            width: '100%',

                            maxWidth: '850px',

                            maxHeight: '90vh',

                            overflowY: 'auto',

                            padding: '25px',

                            borderRadius: '12px'

                        }}

                        onClick={event => event.stopPropagation()}

                        role="dialog"

                        aria-modal="true"

                        aria-labelledby="split-panel-title"

                    >



                        <div

                            style={{

                                display: 'flex',

                                justifyContent: 'space-between',

                                alignItems: 'center'

                            }}

                        >



                            <h2 id="split-panel-title">

                                Expense Splitting

                            </h2>



                            <button

                                type="button"

                                onClick={closeSplitPanel}

                            >

                                Close

                            </button>



                        </div>



                        <hr />



                        {/* Selected Expense */}



                        <h3>{splitExpense.description}</h3>



                        <p>

                            <strong>Expense ID:</strong>{' '}

                            {splitExpense.id}

                        </p>



                        <p>

                            <strong>Total Amount:</strong>{' '}

                            {formatAmount(splitExpense.amount)}

                        </p>



                        <p>

                            <strong>Event:</strong>{' '}

                            {splitExpense.eventName}

                        </p>



                        {/* Loading */}



                        {splitLoading && (

                            <p>Loading expense split information...</p>

                        )}



                        {!splitLoading && (



                            <>



                                {/* Participant Selection */}



                                <h3>Select Participants</h3>



                                <p>

                                    Select the event members who should share this expense.

                                </p>



                                {splitMembers.length === 0 && (



                                    <p>

                                        No event members found.

                                    </p>



                                )}



                                {splitMembers.map(member => {



                                    const userId = Number(getMemberId(member))



                                    const isSelected = selectedUserIds.includes(userId)



                                    return (



                                        <div

                                            key={userId}

                                            style={{

                                                display: 'flex',

                                                alignItems: 'center',

                                                gap: '10px',

                                                padding: '8px',

                                                borderBottom: '1px solid #eeeeee'

                                            }}

                                        >



                                            <input

                                                type="checkbox"

                                                checked={isSelected}

                                                onChange={() => handleParticipantSelection(userId)}

                                            />



                                            <span>

                                                {getMemberName(member)}

                                            </span>



                                            <span>

                                                (ID: {userId})

                                            </span>



                                        </div>



                                    )

                                })}



                                {/* Split Buttons */}



                                <div

                                    style={{

                                        display: 'flex',

                                        flexWrap: 'wrap',

                                        gap: '10px',

                                        marginTop: '20px'

                                    }}

                                >



                                    <button

                                        type="button"

                                        onClick={handleEqualSplit}

                                        disabled={

                                            splitSaving ||

                                            splitLoading ||

                                            selectedUserIds.length === 0

                                        }

                                    >

                                        {splitSaving

                                            ? 'Saving...'

                                            : 'Split Equally'}

                                    </button>



                                    <button

                                        type="button"

                                        onClick={handleCustomSplit}

                                        disabled={

                                            splitSaving ||

                                            splitLoading ||

                                            selectedUserIds.length === 0

                                        }

                                    >

                                        Save Custom Split

                                    </button>



                                </div>



                                <hr />



                                {/* Custom Amount Entry */}



                                <h3>Custom Split Amounts</h3>



                                <p>

                                    Enter the amount each selected member should pay.

                                    The total must equal the expense amount.

                                </p>



                                {splitMembers

                                    .filter(member =>

                                        selectedUserIds.includes(

                                            Number(getMemberId(member))

                                        )

                                    )

                                    .map(member => {



                                        const userId = Number(getMemberId(member))



                                        return (



                                            <div

                                                key={userId}

                                                style={{

                                                    display: 'flex',

                                                    alignItems: 'center',

                                                    gap: '15px',

                                                    marginBottom: '12px'

                                                }}

                                            >



                                                <label style={{ minWidth: '150px' }}>

                                                    {getMemberName(member)}

                                                </label>



                                                <input

                                                    type="number"

                                                    min="0.01"

                                                    step="0.01"

                                                    placeholder="Enter share amount"

                                                    value={customAmounts[userId] ?? ''}

                                                    onChange={event =>

                                                        handleCustomAmountChange(

                                                            userId,

                                                            event.target.value

                                                        )

                                                    }

                                                />



                                            </div>



                                        )

                                    })}



                                {/* Custom Split Total */}



                                <h3>

                                    Custom Total:{' '}

                                    {formatAmount(

                                        selectedUserIds.reduce(

                                            (total, userId) =>

                                                total +

                                                (

                                                    Math.round(

                                                        Number(customAmounts[userId] || 0) * 100

                                                    ) / 100

                                                ),

                                            0

                                        )

                                    )}

                                </h3>



                                <h3>

                                    Remaining:{' '}

                                    {formatAmount(

                                        Number(splitExpense.amount) -

                                        selectedUserIds.reduce(

                                            (total, userId) =>

                                                total +

                                                (

                                                    Math.round(

                                                        Number(customAmounts[userId] || 0) * 100

                                                    ) / 100

                                                ),

                                            0

                                        )

                                    )}

                                </h3>



                                {/* Update Existing Splits */}



                                {expenseSplits.length > 0 && (



                                    <button

                                        type="button"

                                        onClick={handleUpdateSplits}

                                        disabled={splitSaving}

                                    >

                                        {splitSaving

                                            ? 'Updating...'

                                            : 'Update Existing Splits'}

                                    </button>



                                )}



                                <hr />



                                {/* Existing Split Details */}



                                <h3>Existing Expense Splits</h3>



                                {expenseSplits.length === 0 && (



                                    <p>

                                        No split records found for this expense.

                                    </p>



                                )}



                                {expenseSplits.length > 0 && (



                                    <div className="expenses-table-container">



                                        <table className="expenses-table">



                                            <thead>



                                                <tr>

                                                    <th>Split ID</th>

                                                    <th>User ID</th>

                                                    <th>Participant</th>

                                                    <th>Share Amount</th>

                                                </tr>



                                            </thead>



                                            <tbody>



                                                {expenseSplits.map(split => (



                                                    <tr key={split.splitId}>



                                                        <td>{split.splitId}</td>



                                                        <td>{split.userId}</td>



                                                        <td>{split.userName}</td>



                                                        <td>

                                                            {formatAmount(split.shareAmount)}

                                                        </td>



                                                    </tr>



                                                ))}



                                            </tbody>



                                        </table>



                                    </div>



                                )}



                                {/* Delete Splits */}



                                {expenseSplits.length > 0 && (



                                    <button

                                        type="button"

                                        className="delete-expense-button"

                                        onClick={handleDeleteSplits}

                                        disabled={splitDeleting}

                                        style={{ marginTop: '20px' }}

                                    >

                                        {splitDeleting

                                            ? 'Deleting Splits...'

                                            : 'Delete All Splits'}

                                    </button>



                                )}



                            </>

                        )}



                    </div>



                </div>



            )}



            {/* ======================================

                   LOADING EXPENSE DETAILS

               ====================================== */}



            {detailsLoading && (



                <div

                    className="expense-details-overlay"

                    style={{

                        position: 'fixed',

                        inset: 0,

                        backgroundColor: 'rgba(0,0,0,0.55)',

                        display: 'flex',

                        alignItems: 'center',

                        justifyContent: 'center',

                        zIndex: 1000

                    }}

                >



                    <p>Loading expense details...</p>



                </div>



            )}



            {/* ======================================

                   EXPENSE DETAILS POPUP

               ====================================== */}



            {selectedExpense && (



                <div

                    className="expense-details-overlay"

                    onClick={() => setSelectedExpense(null)}

                    style={{

                        position: 'fixed',

                        inset: 0,

                        backgroundColor: 'rgba(0,0,0,0.55)',

                        display: 'flex',

                        alignItems: 'center',

                        justifyContent: 'center',

                        zIndex: 1000,

                        padding: '20px'

                    }}

                >



                    <div

                        className="expense-details-modal"

                        onClick={event => event.stopPropagation()}

                        role="dialog"

                        aria-modal="true"

                        aria-labelledby="expense-details-title"

                        style={{

                            backgroundColor: '#ffffff',

                            color: '#222222',

                            width: '100%',

                            maxWidth: '520px',

                            maxHeight: '85vh',

                            overflowY: 'auto',

                            padding: '24px',

                            borderRadius: '12px'

                        }}

                    >



                        <div className="expense-details-header">



                            <h2 id="expense-details-title">

                                Expense Details

                            </h2>



                            <button

                                type="button"

                                className="close-details-button"

                                onClick={() => setSelectedExpense(null)}

                            >

                                &times;

                            </button>



                        </div>



                        <div className="expense-details-content">



                            <p>

                                <strong>Expense ID:</strong>{' '}

                                {selectedExpense.id}

                            </p>



                            <p>

                                <strong>Description:</strong>{' '}

                                {selectedExpense.description}

                            </p>



                            <p>

                                <strong>Amount:</strong>{' '}

                                {formatAmount(selectedExpense.amount)}

                            </p>



                            <p>

                                <strong>Category:</strong>{' '}

                                {selectedExpense.category}

                            </p>



                            <p>

                                <strong>Expense Date:</strong>{' '}

                                {selectedExpense.expenseDate}

                            </p>



                            <p>

                                <strong>Event:</strong>{' '}

                                {selectedExpense.eventName ||

                                    selectedExpense.eventId ||

                                    'N/A'}

                            </p>



                            <p>

                                <strong>Paid By:</strong>{' '}

                                {selectedExpense.paidByName ||

                                    selectedExpense.paidById ||

                                    'N/A'}

                            </p>



                            {selectedExpense.createdAt && (



                                <p>

                                    <strong>Created At:</strong>{' '}

                                    {selectedExpense.createdAt}

                                </p>



                            )}



                        </div>



                        <button

                            type="button"

                            className="close-details-footer-button"

                            onClick={() => setSelectedExpense(null)}

                        >

                            Close

                        </button>



                    </div>



                </div>



            )}



        </div>

    )

}



export default Expenses