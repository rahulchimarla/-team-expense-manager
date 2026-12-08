import { useEffect, useState } from 'react'
import {
    ResponsiveContainer,
    PieChart,
    Pie,
    Tooltip,
    Legend,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    LineChart,
    Line
} from 'recharts'

import api from '../services/api'
import './Dashboard.css'

function Dashboard() {

    const [events, setEvents] = useState([])
    const [expenses, setExpenses] = useState([])
    const [loading, setLoading] = useState(true)
    const [errorMessage, setErrorMessage] = useState('')

    // Format Indian currency
    const formatAmount = (amount) => {
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR',
            maximumFractionDigits: 2
        }).format(amount || 0)
    }

    // Get API error message
    const getErrorMessage = (error) => {
        const data = error.response?.data

        if (typeof data === 'string') {
            return data
        }

        return data?.message ||
            data?.error ||
            'Unable to load dashboard data.'
    }

    // Load dashboard data
    useEffect(() => {

        let isMounted = true

        const loadDashboardData = async () => {
            try {
                setLoading(true)
                setErrorMessage('')

                const [eventResponse, expenseResponse] =
                    await Promise.all([
                        api.get('/events'),
                        api.get('/expenses')
                    ])

                if (isMounted) {
                    setEvents(eventResponse.data || [])
                    setExpenses(expenseResponse.data || [])
                }

            } catch (error) {

                if (isMounted) {
                    setErrorMessage(getErrorMessage(error))
                }

            } finally {

                if (isMounted) {
                    setLoading(false)
                }
            }
        }

        loadDashboardData()

        return () => {
            isMounted = false
        }

    }, [])

    // Calculate total expenses
    const totalExpenseAmount = expenses.reduce(
        (total, expense) =>
            total + Number(expense.amount || 0),
        0
    )

    // Calculate average expense
    const averageExpense = expenses.length > 0
        ? totalExpenseAmount / expenses.length
        : 0

    // Recent expenses
    const recentExpenses = [...expenses]
        .sort((a, b) => {
            const dateA = new Date(
                a.expenseDate || a.createdAt || 0
            )

            const dateB = new Date(
                b.expenseDate || b.createdAt || 0
            )

            return dateB - dateA
        })
        .slice(0, 5)

    // Category-wise expenses
    const categoryData = Object.values(
        expenses.reduce((result, expense) => {

            const category = expense.category || 'Uncategorized'

            if (!result[category]) {
                result[category] = {
                    name: category,
                    amount: 0
                }
            }

            result[category].amount += Number(expense.amount || 0)

            return result

        }, {})
    )

    // Event-wise expenses
    const eventData = Object.values(
        expenses.reduce((result, expense) => {

            const eventKey = expense.eventId ??
                expense.eventName ??
                'unknown'

            const eventName = expense.eventName ||
                `Event ${eventKey}`

            if (!result[eventKey]) {
                result[eventKey] = {
                    name: eventName,
                    amount: 0
                }
            }

            result[eventKey].amount += Number(expense.amount || 0)

            return result

        }, {})
    )

    // Monthly expense trend
    const monthlyExpenses = expenses.reduce((result, expense) => {

        if (!expense.expenseDate) {
            return result
        }

        const date = new Date(expense.expenseDate)

        if (Number.isNaN(date.getTime())) {
            return result
        }

        const monthKey =
            `${date.getFullYear()}-${String(
                date.getMonth() + 1
            ).padStart(2, '0')}`

        const monthName = date.toLocaleDateString('en-IN', {
            month: 'short',
            year: 'numeric'
        })

        if (!result[monthKey]) {
            result[monthKey] = {
                month: monthName,
                amount: 0,
                sortKey: monthKey
            }
        }

        result[monthKey].amount += Number(expense.amount || 0)

        return result

    }, {})

    const monthlyData = Object.values(monthlyExpenses)
        .sort((a, b) => a.sortKey.localeCompare(b.sortKey))

    const currencyTooltip = (value) => formatAmount(value)

    return (

        <div className="dashboard">

            {/* Page Header */}

            <div className="dashboard-header">

                <div>
                    <span className="dashboard-eyebrow">
                        OVERVIEW
                    </span>

                    <h1>Dashboard</h1>

                    <p>
                        Welcome back! Here's your team expense overview.
                    </p>
                </div>

                <div className="dashboard-date">
                    {new Date().toLocaleDateString('en-IN', {
                        day: 'numeric',
                        month: 'long',
                        year: 'numeric'
                    })}
                </div>

            </div>

            {/* Error Message */}

            {errorMessage && (
                <div className="dashboard-error">
                    {errorMessage}
                </div>
            )}

            {loading ? (

                <div className="dashboard-loading">
                    Loading dashboard...
                </div>

            ) : (

                <>

                    {/* Summary Cards */}

                    <div className="dashboard-cards">

                        <div className="dashboard-card events-card">
                            <div className="card-icon">📅</div>

                            <p>Total Events</p>

                            <h2>{events.length}</h2>

                            <span>Events created</span>
                        </div>

                        <div className="dashboard-card expenses-card">
                            <div className="card-icon">💰</div>

                            <p>Total Expenses</p>

                            <h2>{formatAmount(totalExpenseAmount)}</h2>

                            <span>All team expenses</span>
                        </div>

                        <div className="dashboard-card records-card">
                            <div className="card-icon">📊</div>

                            <p>Expense Records</p>

                            <h2>{expenses.length}</h2>

                            <span>Total recorded expenses</span>
                        </div>

                        <div className="dashboard-card average-card">
                            <div className="card-icon">📈</div>

                            <p>Average Expense</p>

                            <h2>{formatAmount(averageExpense)}</h2>

                            <span>Average per expense</span>
                        </div>

                    </div>

                    {/* Analytics */}

                    <div className="dashboard-section">

                        <div className="section-heading">
                            <div>
                                <h2>Expense Analytics</h2>
                                <p>Understand where your team spends money.</p>
                            </div>
                        </div>

                        <div className="chart-grid">

                            {/* Category Chart */}

                            <div className="chart-card">

                                <h3>Category-wise Expenses</h3>

                                {categoryData.length === 0 ? (

                                    <p className="empty-chart">
                                        No category data available.
                                    </p>

                                ) : (

                                    <ResponsiveContainer width="100%" height={300}>

                                        <PieChart>

                                            <Pie
                                                data={categoryData}
                                                dataKey="amount"
                                                nameKey="name"
                                                cx="50%"
                                                cy="50%"
                                                outerRadius={95}
                                                label
                                            />

                                            <Tooltip formatter={currencyTooltip} />

                                            <Legend />

                                        </PieChart>

                                    </ResponsiveContainer>

                                )}

                            </div>

                            {/* Event Chart */}

                            <div className="chart-card">

                                <h3>Event-wise Expenses</h3>

                                {eventData.length === 0 ? (

                                    <p className="empty-chart">
                                        No event expense data available.
                                    </p>

                                ) : (

                                    <ResponsiveContainer width="100%" height={300}>

                                        <BarChart data={eventData}>

                                            <CartesianGrid
                                                strokeDasharray="3 3"
                                                vertical={false}
                                            />

                                            <XAxis
                                                dataKey="name"
                                                tick={{ fontSize: 12 }}
                                            />

                                            <YAxis />

                                            <Tooltip formatter={currencyTooltip} />

                                            <Bar
                                                dataKey="amount"
                                                fill="#4f46e5"
                                                radius={[8, 8, 0, 0]}
                                            />

                                        </BarChart>

                                    </ResponsiveContainer>

                                )}

                            </div>

                        </div>

                    </div>

                    {/* Monthly Trend */}

                    <div className="dashboard-section">

                        <div className="chart-card monthly-chart">

                            <h3>Monthly Expense Trend</h3>

                            {monthlyData.length === 0 ? (

                                <p className="empty-chart">
                                    No monthly expense data available.
                                </p>

                            ) : (

                                <ResponsiveContainer width="100%" height={320}>

                                    <LineChart data={monthlyData}>

                                        <CartesianGrid
                                            strokeDasharray="3 3"
                                            vertical={false}
                                        />

                                        <XAxis dataKey="month" />

                                        <YAxis />

                                        <Tooltip formatter={currencyTooltip} />

                                        <Line
                                            type="monotone"
                                            dataKey="amount"
                                            stroke="#16a34a"
                                            strokeWidth={3}
                                            dot={{ r: 5 }}
                                            activeDot={{ r: 7 }}
                                        />

                                    </LineChart>

                                </ResponsiveContainer>

                            )}

                        </div>

                    </div>

                    {/* Recent Activity */}

                    <div className="dashboard-section">

                        <div className="section-heading">
                            <div>
                                <h2>Recent Activity</h2>
                                <p>Your latest team expenses.</p>
                            </div>
                        </div>

                        <div className="recent-activity-card">

                            {recentExpenses.length === 0 ? (

                                <p className="empty-chart">
                                    No recent expenses available.
                                </p>

                            ) : (

                                <div className="activity-table-wrapper">

                                    <table className="activity-table">

                                        <thead>
                                            <tr>
                                                <th>Description</th>
                                                <th>Category</th>
                                                <th>Event</th>
                                                <th>Date</th>
                                                <th>Amount</th>
                                            </tr>
                                        </thead>

                                        <tbody>

                                            {recentExpenses.map((expense, index) => (

                                                <tr key={expense.id ?? index}>

                                                    <td className="activity-description">
                                                        {expense.description || 'Expense'}
                                                    </td>

                                                    <td>
                                                        <span className="category-badge">
                                                            {expense.category || 'Other'}
                                                        </span>
                                                    </td>

                                                    <td>
                                                        {expense.eventName || '-'}
                                                    </td>

                                                    <td>
                                                        {expense.expenseDate || '-'}
                                                    </td>

                                                    <td className="activity-amount">
                                                        {formatAmount(expense.amount)}
                                                    </td>

                                                </tr>

                                            ))}

                                        </tbody>

                                    </table>

                                </div>

                            )}

                        </div>

                    </div>

                </>

            )}

        </div>
    )
}

export default Dashboard