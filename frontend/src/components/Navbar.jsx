import { useNavigate } from 'react-router-dom'

function Navbar() {

    const navigate = useNavigate()

    // Get logged-in user details
    const user = JSON.parse(
        localStorage.getItem('user') ||
        sessionStorage.getItem('user') ||
        'null'
    )

    const handleLogout = () => {

        // Remove authentication details
        localStorage.removeItem('token')
        localStorage.removeItem('user')

        sessionStorage.removeItem('token')
        sessionStorage.removeItem('user')

        // Redirect to login page
        navigate('/login', { replace: true })

    }

    return (

        <nav className="navbar">

            <div className="navbar-brand">

                <h2>Team Expense Manager</h2>

            </div>

            <div className="navbar-user">

                <span>
                    Welcome, {user?.fullName || 'User'}
                </span>

                <button
                    onClick={handleLogout}
                    className="logout-button"
                >
                    Logout
                </button>

            </div>

        </nav>

    )

}

export default Navbar