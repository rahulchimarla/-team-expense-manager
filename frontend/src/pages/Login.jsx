import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../services/api'

function Login() {

    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [rememberMe, setRememberMe] = useState(false)

    const [errorMessage, setErrorMessage] = useState('')
    const [loading, setLoading] = useState(false)

    const handleLogin = async (e) => {

        e.preventDefault()

        setErrorMessage('')

        try {

            setLoading(true)

            const response = await api.post('/auth/login', {
                email,
                password
            })

            const loginData = response.data

            // Store JWT token
            const storage = rememberMe ? localStorage : sessionStorage

            storage.setItem('token', loginData.token)

            // Store logged-in user details
            storage.setItem('user', JSON.stringify({
                userId: loginData.userId,
                fullName: loginData.fullName,
                email: loginData.email
            }))

            // Navigate to dashboard
            navigate('/dashboard')

        } catch (error) {

            const responseData = error.response?.data

            const message =
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Invalid email or password.'

            setErrorMessage(message)

        } finally {

            setLoading(false)

        }
    }

    return (

        <div className="login-container">

            <div className="login-card">

                <h1>Team Expense Manager</h1>

                <p className="login-subtitle">
                    Welcome back! Please login to your account.
                </p>

                <form onSubmit={handleLogin}>

                    <div className="form-group">

                        <label>Email Address</label>

                        <input
                            type="email"
                            placeholder="Enter your email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label>Password</label>

                        <input
                            type="password"
                            placeholder="Enter your password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />

                    </div>

                    <div className="login-options">

                        <label className="remember-me">

                            <input
                                type="checkbox"
                                checked={rememberMe}
                                onChange={(e) => setRememberMe(e.target.checked)}
                            />

                            Remember Me

                        </label>

                        <Link to="/forgot-password">
                            Forgot Password?
                        </Link>

                    </div>

                    {errorMessage && (
                        <p style={{ color: 'red', marginBottom: '15px' }}>
                            {errorMessage}
                        </p>
                    )}

                    <button
                        type="submit"
                        className="login-button"
                        disabled={loading}
                    >
                        {loading ? 'Logging in...' : 'Login'}
                    </button>

                </form>

                <p className="register-link">

                    Don't have an account? <Link to="/register">Register</Link>

                </p>

            </div>

        </div>

    )
}

export default Login