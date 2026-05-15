import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../services/api';

function Login() {
    const [form, setForm] = useState({ username: '', password: '' });
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        try {
            const res = await api.post('/auth/login', form);
            localStorage.setItem('token', res.data.token);
            localStorage.setItem('username', res.data.username);
            localStorage.setItem('role', res.data.role);
            const role = res.data.role;
            if (role === 'STUDENT') navigate('/dashboard/student');
            else if (role === 'TRAINER') navigate('/dashboard/trainer');
            else navigate('/dashboard/admin');
        } catch (err) {
            setError(err.response?.data?.error || 'Identifiants incorrects');
        } finally { setLoading(false); }
    };

    return (
        <div style={{
            minHeight: '85vh',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            padding: '2rem',
            position: 'relative',
        }}>
            {/* Background glow */}
            <div style={{
                position: 'fixed', top: '30%', left: '50%', transform: 'translate(-50%,-50%)',
                width: '500px', height: '500px',
                background: 'radial-gradient(circle, rgba(124,92,252,0.1) 0%, transparent 70%)',
                pointerEvents: 'none',
            }} />

            <div style={{ width: '100%', maxWidth: '420px', position: 'relative', zIndex: 1 }}>
                {/* Logo */}
                <div style={{ textAlign: 'center', marginBottom: '2.5rem' }}>
                    <Link to="/" style={{
                        fontFamily: 'Syne, sans-serif',
                        fontWeight: 800, fontSize: '1.5rem',
                        background: 'linear-gradient(135deg, #a78bfa, #22d3ee)',
                        WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent',
                        backgroundClip: 'text', textDecoration: 'none',
                    }}>
                        📚 EduPlatform
                    </Link>
                    <h1 style={{
                        fontFamily: 'Syne, sans-serif',
                        fontSize: '1.8rem', fontWeight: 800,
                        marginTop: '1.5rem', marginBottom: '0.4rem',
                    }}>Bon retour 👋</h1>
                    <p style={{ color: 'var(--text-3)', fontSize: '0.9rem' }}>
                        Connectez-vous pour continuer votre apprentissage
                    </p>
                </div>

                <div className="dashboard-card" style={{ padding: '2rem' }}>
                    {error && (
                        <div className="alert alert-danger" style={{ marginBottom: '1.5rem' }}>
                            ⚠️ {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>
                        <div style={{ marginBottom: '1.25rem' }}>
                            <label className="form-label">Nom d'utilisateur</label>
                            <input
                                type="text"
                                name="username"
                                className="form-control"
                                placeholder="votre_username"
                                autoComplete="username"
                                value={form.username}
                                onChange={e => setForm({ ...form, username: e.target.value })}
                                required
                            />
                        </div>
                        <div style={{ marginBottom: '1.75rem' }}>
                            <label className="form-label">Mot de passe</label>
                            <input
                                type="password"
                                name="password"
                                className="form-control"
                                placeholder="••••••••"
                                autoComplete="current-password"
                                value={form.password}
                                onChange={e => setForm({ ...form, password: e.target.value })}
                                required
                            />
                        </div>
                        <button
                            type="submit"
                            className="btn btn-primary w-100"
                            disabled={loading}
                            style={{ padding: '0.75rem', fontSize: '0.95rem' }}
                        >
                            {loading ? (
                                <span>
                                    <span className="spinner-border spinner-border-sm me-2" />
                                    Connexion…
                                </span>
                            ) : 'Se connecter →'}
                        </button>
                    </form>
                </div>

                <p style={{ textAlign: 'center', marginTop: '1.5rem', color: 'var(--text-3)', fontSize: '0.88rem' }}>
                    Pas de compte ?{' '}
                    <Link to="/register" style={{ color: 'var(--violet-light)', fontWeight: 600 }}>
                        S'inscrire gratuitement
                    </Link>
                </p>
            </div>
        </div>
    );
}

export default Login;