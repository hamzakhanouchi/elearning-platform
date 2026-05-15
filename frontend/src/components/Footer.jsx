import React from 'react';

function Footer() {
    return (
        <footer style={{ marginTop: '5rem', paddingTop: '3rem', paddingBottom: '2rem' }}>
            <div className="container">
                <div className="row">
                    <div className="col-md-4 mb-4">
                        <div style={{
                            fontFamily: 'Syne, sans-serif',
                            fontWeight: 800, fontSize: '1.2rem',
                            background: 'linear-gradient(135deg, #a78bfa, #22d3ee)',
                            WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent',
                            backgroundClip: 'text',
                            marginBottom: '0.75rem',
                        }}>
                            📚 EduPlatform
                        </div>
                        <p className="text-muted" style={{ fontSize: '0.85rem', lineHeight: 1.7, maxWidth: '240px' }}>
                            Plateforme e-learning moderne — Spring Boot, React, Bootstrap.
                            Apprenez à votre rythme avec des experts certifiés.
                        </p>
                    </div>
                    <div className="col-md-4 mb-4">
                        <h5>Navigation</h5>
                        <ul style={{ listStyle: 'none', padding: 0 }}>
                            {[
                                { href: '/', label: 'Accueil' },
                                { href: '/courses', label: 'Tous les cours' },
                                { href: '/login', label: 'Connexion' },
                                { href: '/register', label: 'Inscription' },
                            ].map(link => (
                                <li key={link.href} style={{ marginBottom: '0.4rem' }}>
                                    <a href={link.href} className="text-muted" style={{
                                        fontSize: '0.85rem', transition: 'all 0.2s',
                                    }}>
                                        → {link.label}
                                    </a>
                                </li>
                            ))}
                        </ul>
                    </div>
                    <div className="col-md-4 mb-4">
                        <h5>Contact</h5>
                        <div style={{ fontSize: '0.85rem' }}>
                            <p style={{ color: 'var(--text-3)', marginBottom: '0.4rem' }}>
                                📧 support@eduplatform.com
                            </p>
                            <p style={{ color: 'var(--text-3)', marginBottom: '0' }}>
                                📍 Casablanca, Maroc
                            </p>
                        </div>
                        <div style={{
                            marginTop: '1.25rem',
                            padding: '0.75rem 1rem',
                            background: 'rgba(124,92,252,0.08)',
                            border: '1px solid rgba(124,92,252,0.2)',
                            borderRadius: '12px',
                            fontSize: '0.8rem',
                            color: 'var(--violet-light)',
                        }}>
                            🔒 Données sécurisées & hébergement local
                        </div>
                    </div>
                </div>

                <div style={{
                    borderTop: '1px solid var(--glass-border)',
                    paddingTop: '1.5rem',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '0.75rem',
                }}>
                    <p style={{ color: 'var(--text-3)', fontSize: '0.8rem', margin: 0 }}>
                        © {new Date().getFullYear()} EduPlatform. Tous droits réservés.
                    </p>
                    <div style={{ display: 'flex', gap: '0.4rem' }}>
                        {['React', 'Spring Boot', 'Bootstrap'].map(tech => (
                            <span key={tech} style={{
                                background: 'var(--glass)',
                                border: '1px solid var(--glass-border)',
                                borderRadius: '99px',
                                padding: '0.2rem 0.65rem',
                                fontSize: '0.72rem',
                                color: 'var(--text-3)',
                                fontWeight: 500,
                            }}>{tech}</span>
                        ))}
                    </div>
                </div>
            </div>
        </footer>
    );
}

export default Footer;