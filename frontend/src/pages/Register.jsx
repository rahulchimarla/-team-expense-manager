import { useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'

function Register() {

    const [fullName, setFullName] = useState('')
    const [email, setEmail] = useState('')
    const [phoneNumber, setPhoneNumber] = useState('')
    const [password, setPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')

    const [errorMessage, setErrorMessage] = useState('')
    const [successMessage, setSuccessMessage] = useState('')
    const [loading, setLoading] = useState(false)

    const handleRegister = async (e) => {
        e.preventDefault()

        setErrorMessage('')
        setSuccessMessage('')

        if (password !== confirmPassword) {
            setErrorMessage('Passwords do not match')
            return
        }

        try {
            setLoading(true)

            const response = await api.post('/users/register', {
                fullName,
                email,
                password,
                phoneNumber
            })

            setSuccessMessage('Registration successful! You can now login.')

            console.log('Registered User:', response.data)

        } catch (error) {

            const responseData = error.response?.data

            const message =
                typeof responseData === 'string'
                    ? responseData
                    : responseData?.message || 'Registration failed. Please try again.'

            setErrorMessage(message)

        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="login-container">
            <div className="login-card">

                <h1>Create Account</h1>

                <p className="login-subtitle">
                    Register to start managing your team expenses.
                </p>

                <form onSubmit={handleRegister}>

                    <div className="form-group">
                        <label>Full Name</label>
                        <input
                            type="text"
                            placeholder="Enter your full name"
                            value={fullName}
                            onChange={(e) => setFullName(e.target.value)}
                            required
                        />
                    </div>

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
                        <label>Phone Number</label>
                        <input
                            type="tel"
                            placeholder="Enter your phone number"
                            value={phoneNumber}
                            onChange={(e) => setPhoneNumber(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Password</label>
                        <input
                            type="password"
                            placeholder="Create a password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            minLength={6}
                        />
                    </div>

                    <div className="form-group">
                        <label>Confirm Password</label>
                        <input
                            type="password"
                            placeholder="Confirm your password"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                            required
                        />
                    </div>

                    {errorMessage && (
                        <p style={{ color: 'red', marginBottom: '15px' }}>
                            {errorMessage}
                        </p>
                    )}

                    {successMessage && (
                        <p style={{ color: 'green', marginBottom: '15px' }}>
                            {successMessage}
                        </p>
                    )}

                    <button
                        type="submit"
                        className="login-button"
                        disabled={loading}
                    >
                        {loading ? 'Registering...' : 'Register'}
                    </button>

                </form>

                <p className="register-link">
                    Already have an account? <Link to="/login">Login</Link>
                </p>

            </div>
        </div>
    )
}

export default Register