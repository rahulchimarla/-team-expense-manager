import { Routes, Route, Navigate } from 'react-router-dom'

// Pages
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import Events from './pages/Events'
import Expenses from './pages/Expenses'
import Balances from './pages/Balances'
import Settlements from './pages/Settlements'

// Components
import Navbar from './components/Navbar'
import Sidebar from './components/Sidebar'
import Footer from './components/Footer'
import ProtectedRoute from './components/ProtectedRoute'

import './App.css'

// Common Layout
function MainLayout({ children }) {

    return (

        <div className="app-layout">

            <Navbar />

            <div className="main-container">

                <Sidebar />

                <main className="main-content">
                    {children}
                </main>

            </div>

            <Footer />

        </div>

    )

}

function App() {

    return (

        <Routes>

            <Route path="/" element={<Navigate to="/login" replace />} />

            {/* Authentication Pages */}

            <Route path="/login" element={<Login />} />

            <Route path="/register" element={<Register />} />

            {/* Protected Application Pages */}

            <Route
                path="/dashboard"
                element={
                    <ProtectedRoute>
                        <MainLayout>
                            <Dashboard />
                        </MainLayout>
                    </ProtectedRoute>
                }
            />

            <Route
                path="/events"
                element={
                    <ProtectedRoute>
                        <MainLayout>
                            <Events />
                        </MainLayout>
                    </ProtectedRoute>
                }
            />

            <Route
                path="/expenses"
                element={
                    <ProtectedRoute>
                        <MainLayout>
                            <Expenses />
                        </MainLayout>
                    </ProtectedRoute>
                }
            />

            <Route
                path="/balances"
                element={
                    <ProtectedRoute>
                        <MainLayout>
                            <Balances />
                        </MainLayout>
                    </ProtectedRoute>
                }
            />

            <Route
                path="/settlements"
                element={
                    <ProtectedRoute>
                        <MainLayout>
                            <Settlements />
                        </MainLayout>
                    </ProtectedRoute>
                }
            />

            <Route path="*" element={<Navigate to="/login" replace />} />

        </Routes>

    )

}

export default App