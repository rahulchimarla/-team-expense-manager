import { Link } from 'react-router-dom'
import './Home.css'

function Home() {
    return (
        <div className="home-page">

            {/* Navbar */}
            <nav className="home-navbar">
                <Link to="/" className="home-logo">
                    Team<span>Expense</span>
                </Link>

                <div className="home-nav-links">
                    <a href="#home">Home</a>
                    <a href="#features">Features</a>
                    <a href="#about">About</a>
                    <Link to="/login" className="home-login-link">
                        Login
                    </Link>
                    <Link to="/register" className="home-register-btn">
                        Get Started
                    </Link>
                </div>
            </nav>

            {/* Hero Section */}
            <section className="home-hero" id="home">
                <div className="home-hero-content">
                    <span className="home-badge">
                        SMART TEAM EXPENSE MANAGEMENT
                    </span>

                    <h1>
                        Manage Team Expenses.
                        <span> Simplify Every Split.</span>
                    </h1>

                    <p>
                        Track shared expenses, manage group events,
                        calculate balances and settle payments easily.
                        Everything your team needs in one place.
                    </p>

                    <div className="home-hero-buttons">
                        <Link to="/register" className="home-primary-btn">
                            Get Started →
                        </Link>

                        <Link to="/login" className="home-secondary-btn">
                            Login to Account
                        </Link>
                    </div>

                    <div className="home-trust-text">
                        Simple • Transparent • Organized
                    </div>
                </div>

                <div className="home-hero-visual">
                    <div className="home-dashboard-card">
                        <div className="home-card-header">
                            <div>
                                <small>TEAM OVERVIEW</small>
                                <h3>Expense Summary</h3>
                            </div>
                            <span className="home-card-icon">₹</span>
                        </div>

                        <div className="home-total-box">
                            <small>Total Group Expenses</small>
                            <h2>₹24,500</h2>
                            <span>Shared expenses made simple</span>
                        </div>

                        <div className="home-stat-row">
                            <div className="home-stat">
                                <span>👥</span>
                                <div>
                                    <small>Members</small>
                                    <strong>08</strong>
                                </div>
                            </div>

                            <div className="home-stat">
                                <span>📅</span>
                                <div>
                                    <small>Events</small>
                                    <strong>05</strong>
                                </div>
                            </div>
                        </div>

                        <div className="home-activity">
                            <div className="home-activity-heading">
                                Recent Activity
                                <span>•••</span>
                            </div>

                            <div className="home-activity-item">
                                <span className="home-activity-icon">🍕</span>
                                <div>
                                    <strong>Food Expenses</strong>
                                    <small>Group activity</small>
                                </div>
                                <b>₹1,200</b>
                            </div>

                            <div className="home-activity-item">
                                <span className="home-activity-icon">🚗</span>
                                <div>
                                    <strong>Travel Expenses</strong>
                                    <small>Group activity</small>
                                </div>
                                <b>₹2,500</b>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            {/* Features */}
            <section className="home-features" id="features">
                <div className="home-section-heading">
                    <span>OUR FEATURES</span>
                    <h2>Everything Your Team Needs</h2>
                    <p>Manage group spending without confusion or complicated calculations.</p>
                </div>

                <div className="home-feature-grid">
                    <div className="home-feature-card">
                        <div className="home-feature-icon">📅</div>
                        <h3>Event Management</h3>
                        <p>Create group events, invite members and organize shared activities.</p>
                    </div>

                    <div className="home-feature-card">
                        <div className="home-feature-icon">💳</div>
                        <h3>Expense Tracking</h3>
                        <p>Add, update and track expenses with an organized expense history.</p>
                    </div>

                    <div className="home-feature-card">
                        <div className="home-feature-icon">📊</div>
                        <h3>Balance Tracking</h3>
                        <p>Understand who paid and who owes money with clear balances.</p>
                    </div>

                    <div className="home-feature-card">
                        <div className="home-feature-icon">🤝</div>
                        <h3>Easy Settlements</h3>
                        <p>Keep track of payments and simplify settling shared expenses.</p>
                    </div>
                </div>
            </section>

            {/* How It Works */}
            <section className="home-about" id="about">
                <div className="home-section-heading">
                    <span>HOW IT WORKS</span>
                    <h2>Three Simple Steps</h2>
                    <p>Start managing your team's expenses in just a few steps.</p>
                </div>

                <div className="home-steps">
                    <div className="home-step">
                        <div className="home-step-number">01</div>
                        <h3>Create an Account</h3>
                        <p>Register and get started with your expense manager.</p>
                    </div>

                    <div className="home-step">
                        <div className="home-step-number">02</div>
                        <h3>Create an Event</h3>
                        <p>Organize an event and add your team members.</p>
                    </div>

                    <div className="home-step">
                        <div className="home-step-number">03</div>
                        <h3>Track & Settle</h3>
                        <p>Record expenses, view balances and manage settlements.</p>
                    </div>
                </div>
            </section>

            {/* CTA */}
            <section className="home-cta">
                <h2>Ready to Simplify Team Expenses?</h2>
                <p>Bring your team expenses together in one organized place.</p>
                <Link to="/register" className="home-cta-btn">
                    Create Your Free Account →
                </Link>
            </section>

            {/* Footer */}
            <footer className="home-footer">
                <Link to="/" className="home-logo">
                    Team<span>Expense</span>
                </Link>
                <p>Making shared expenses simple and transparent.</p>
                <small>© 2026 Team Expense Manager. All rights reserved.</small>
            </footer>

        </div>
    )
}

export default Home