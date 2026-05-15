import React from 'react';
import { Link, useNavigate } from 'react-router-dom';

function Header() {
    const navigate = useNavigate();
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    const role = localStorage.getItem('role');

    const handleLogout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('role');
        navigate('/login');
    };

    let dashboardLink = '';
    if (role === 'STUDENT') dashboardLink = '/dashboard/student';
    else if (role === 'TRAINER') dashboardLink = '/dashboard/trainer';
    else if (role === 'ADMIN') dashboardLink = '/dashboard/admin';

    const roleLabel = role === 'STUDENT' ? '🎓' : role === 'TRAINER' ? '🏫' : role === 'ADMIN' ? '🔐' : '';

    return (
        <nav className="navbar navbar-expand-lg sticky-top">
            <div className="container">
                <Link className="navbar-brand" to="/" style={{ textDecoration: 'none' }}>
                    📚 EduPlatform
                </Link>

                <button
                    className="navbar-toggler"
                    type="button"
                    data-bs-toggle="collapse"
                    data-bs-target="#navbarNav"
                    aria-controls="navbarNav"
                    aria-expanded="false"
                    aria-label="Toggle navigation"
                >
                    <span className="navbar-toggler-icon" style={{ filter: 'invert(1)' }}></span>
                </button>

                <div className="collapse navbar-collapse" id="navbarNav">
                    <ul className="navbar-nav ms-auto align-items-center gap-1">
                        <li className="nav-item">
                            <Link className="nav-link" to="/">Accueil</Link>
                        </li>
                        <li className="nav-item">
                            <Link className="nav-link" to="/courses">Cours</Link>
                        </li>

                        {!token ? (
                            <>
                                <li className="nav-item" style={{ marginLeft: '0.5rem' }}>
                                    <Link className="nav-link" to="/login">Connexion</Link>
                                </li>
                                <li className="nav-item" style={{ marginLeft: '0.25rem' }}>
                                    <Link className="btn btn-primary btn-sm" to="/register"
                                          style={{ padding: '0.45rem 1.1rem' }}>
                                        S'inscrire
                                    </Link>
                                </li>
                            </>
                        ) : (
                            <>
                                <li className="nav-item" style={{ marginLeft: '0.5rem' }}>
                                    <Link className="nav-link" to={dashboardLink}>Dashboard</Link>
                                </li>
                                <li className="nav-item dropdown" style={{ marginLeft: '0.25rem' }}>
                                    <button
                                        className="btn dropdown-toggle"
                                        data-bs-toggle="dropdown"
                                        aria-expanded="false"
                                        style={{ fontSize: '0.85rem' }}
                                    >
                                        {roleLabel} {username}
                                    </button>
                                    <ul className="dropdown-menu dropdown-menu-end">
                                        <li>
                                            <span style={{
                                                display: 'block',
                                                padding: '0.4rem 0.8rem',
                                                fontSize: '0.75rem',
                                                color: 'var(--text-3)',
                                                textTransform: 'uppercase',
                                                letterSpacing: '0.06em',
                                                fontWeight: 600,
                                            }}>
                                                {role}
                                            </span>
                                        </li>
                                        <li><hr style={{ margin: '0.25rem 0', borderColor: 'var(--glass-border)' }} /></li>
                                        <li>
                                            <Link className="dropdown-item" to={dashboardLink}>
                                                📊 Mon dashboard
                                            </Link>
                                        </li>
                                        <li>
                                            <button className="dropdown-item" onClick={handleLogout}
                                                    style={{ color: '#f87171 !important' }}>
                                                🚪 Déconnexion
                                            </button>
                                        </li>
                                    </ul>
                                </li>
                            </>
                        )}
                    </ul>
                </div>
            </div>
        </nav>
    );
}

export default Header;